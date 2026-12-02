/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * 'License'); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * 'AS IS' BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package fr.nereide.test.usages

import com.intellij.codeInsight.TargetElementUtil
import com.intellij.codeInsight.navigation.actions.GotoDeclarationOrUsageHandler2.GTDUOutcome
import com.intellij.find.FindManager
import com.intellij.find.findUsages.FindUsagesHandler
import com.intellij.find.findUsages.FindUsagesHandlerFactory.OperationMode
import com.intellij.find.findUsages.FindUsagesOptions
import com.intellij.find.impl.FindManagerBase
import com.intellij.psi.PsiReference
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlAttributeValue
import com.intellij.psi.xml.XmlTag
import com.intellij.usageView.UsageInfo
import com.intellij.usages.UsageTarget
import com.intellij.usages.UsageTargetUtil
import com.intellij.util.Processor
import fr.nereide.reference.common.ServiceReference
import fr.nereide.usage.OfbizNameUsageTargetProvider

/**
 * Find usages and ctrl+click on service names: one service defined in a servicedef file, used in a screen,
 * in a controller, in groovy and in java.
 */
// codenarc-disable DuplicateStringLiteral
class TestServiceUsages extends BaseUsageTestCase {

    private static final String FOO = 'fooService'
    private static final int FOO_USAGES = 4
    private static final List<String> FOO_USAGE_FILES =
            ['FooScreens.xml', 'controller.xml', 'FooScript.groovy', 'FooEvents.java']

    void testCtrlClickOnTheServiceNameShowsItsUsages() {
        myFixture.configureByFile(SERVICE_DEF)
        moveCaretTo(FOO)
        assert gtduOutcome() == GTDUOutcome.SU :
                "ctrl+click on a service name must show its usages, got ${gtduOutcome()}"
    }

    void testCtrlClickOnAServiceUsageGoesToTheDefinition() {
        myFixture.configureByFile(SCREEN_FILE)
        moveCaretTo(FOO)
        assert gtduOutcome() == GTDUOutcome.GTD :
                "ctrl+click on a service usage must go to the definition, got ${gtduOutcome()}"
    }

    /**
     * The searched name is the definition itself, and only it: a target reduced to the caret offset would
     * describe the usages with a single letter.
     */
    void testTheServiceNameIsTheWholeTarget() {
        myFixture.configureByFile(SERVICE_DEF)
        moveCaretTo(FOO)
        assertTheOnlyTargetIs(serviceDefinitionOf(FOO))
        assertTheDeclarationCoversTheName(serviceDefinitionOf(FOO))
    }

    void testTheServiceNameCarriesNoReference() {
        myFixture.configureByFile(SERVICE_DEF)
        moveCaretTo(FOO)
        assert TargetElementUtil.findReference(myFixture.editor, myFixture.caretOffset) == null
    }

    void testFindUsagesListsTheUsagesOfEveryLanguage() {
        myFixture.configureByFile(SERVICE_DEF)
        List<UsageInfo> usages = myFixture.findUsages(serviceDefinitionOf(FOO)) as List<UsageInfo>
        assert usages.size() == FOO_USAGES :
                "expected $FOO_USAGES usages but got ${usages.collect { UsageInfo usage -> usage.file?.name }}"
        assert (usages.collect { UsageInfo usage -> usage.file.name } as Set) == (FOO_USAGE_FILES as Set)
    }

    void testFindUsagesOfAnUnusedServiceIsEmpty() {
        myFixture.configureByFile(SERVICE_DEF)
        assert myFixture.findUsages(serviceDefinitionOf('barService')).empty
    }

    /**
     * The platform handler is the one of the usages popup: no custom handler is needed, the references search
     * of the service definition is enough.
     */
    void testThePlatformHandlerFindsTheUsages() {
        myFixture.configureByFile(SERVICE_DEF)
        XmlAttributeValue definition = serviceDefinitionOf(FOO)
        /* codenarc-disable UnnecessaryGetter */
        FindUsagesHandler handler = ((FindManagerBase) FindManager.getInstance(project)).findUsagesManager
        /* codenarc-enable UnnecessaryGetter */
                .getFindUsagesHandler(definition, OperationMode.USAGES_WITH_DEFAULT_OPTIONS)
        assert handler != null : 'the usages popup needs a handler for a service name'

        List<UsageInfo> usages = []
        FindUsagesOptions options = handler.getFindUsagesOptions(null)
        assert options.isUsages
        Processor<UsageInfo> collect = { UsageInfo info -> usages << info; return true } as Processor<UsageInfo>
        handler.processElementUsages(definition, collect, options)
        assert usages.size() == FOO_USAGES :
                "expected $FOO_USAGES usages but got ${usages.collect { UsageInfo usage -> usage.file?.name }}"
    }

    void testTheFindUsagesTargetIsTheDefinition() {
        myFixture.configureByFile(SERVICE_DEF)
        moveCaretTo(FOO)
        UsageTarget[] targets = UsageTargetUtil.findUsageTargets(myFixture.editor, myFixture.file)
        assert targets.length == 1 : "expected one usage target but got ${targets.length}"
        assert targets[0].element.isEquivalentTo(serviceDefinitionOf(FOO)) :
                "the usage target must be the service definition, got ${targets[0].element.text}"
    }

    void testThereIsNoFindUsagesTargetOffTheServiceName() {
        myFixture.configureByFile(SERVICE_DEF)
        XmlTag serviceTag = PsiTreeUtil.getParentOfType(
                myFixture.file.findElementAt(myFixture.file.text.indexOf('<service name=') + 1), XmlTag)
        myFixture.editor.caretModel.moveToOffset(serviceTag.textRange.startOffset + 1)
        UsageTarget[] targets = new OfbizNameUsageTargetProvider().getTargets(myFixture.editor, myFixture.file)
        assert targets == UsageTarget.EMPTY_ARRAY
    }

    /**
     * The name is declared on the name itself and nowhere else, and the plugin only answers there: the
     * ctrl+click elsewhere in the service tag keeps its default behaviour.
     */
    void testTheServiceNameIsTheOnlyDeclaration() {
        myFixture.configureByFile(SERVICE_DEF)
        moveCaretTo(FOO)
        assertTheDeclarationCoversTheName(serviceDefinitionOf(FOO))
        assertNoDeclarationOn(serviceTag().textRange.startOffset + 1, 'the service tag name')
        assertNoDeclarationOn(serviceTag().getAttribute('name').textRange.startOffset + 1,
                'the name attribute name')
    }

    void testThePluginAnswersOnTheServiceNameOnly() {
        myFixture.configureByFile(SERVICE_DEF)
        ['location="org.ofbiz.FooEvents"', 'name="foo"'].each { String text ->
            moveCaretIntoValue(text)
            UsageTarget[] targets = new OfbizNameUsageTargetProvider().getTargets(myFixture.editor, myFixture.file)
            assert targets == UsageTarget.EMPTY_ARRAY : "no usage target is expected on $text"
        }
    }

    /**
     * Every usage resolves to the service name definition: this is what the usages search relies on, and
     * what keeps ctrl+click on a usage going to the definition.
     */
    void testTheServiceUsageStillResolvesToTheDefinition() {
        [SCREEN_FILE, CONTROLLER_FILE, GROOVY_FILE, JAVA_FILE].each { String path ->
            myFixture.configureByFile(path)
            moveCaretTo(FOO)
            PsiReference reference = referenceAtCaret()
            assert reference instanceof ServiceReference :
                    "$path: expected a service reference, got ${reference.class}"
            assert reference.resolve().isEquivalentTo(serviceDefinitionOf(FOO)) :
                    "$path: the usage must resolve to the definition"
        }
    }

    private XmlTag serviceTag() {
        return PsiTreeUtil.findChildrenOfType(myFixture.file, XmlTag).find { XmlTag tag -> tag.name == 'service' }
    }

}
// codenarc-enable DuplicateStringLiteral
