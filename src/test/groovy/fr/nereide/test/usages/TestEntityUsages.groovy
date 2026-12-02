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
import com.intellij.codeInsight.navigation.actions.GotoDeclarationOrUsageHandler2
import com.intellij.codeInsight.navigation.actions.GotoDeclarationOrUsageHandler2.GTDUOutcome
import com.intellij.find.FindManager
import com.intellij.find.findUsages.FindUsagesHandler
import com.intellij.find.findUsages.FindUsagesHandlerFactory.OperationMode
import com.intellij.find.findUsages.FindUsagesOptions
import com.intellij.find.impl.FindManagerBase
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiReference
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlAttribute
import com.intellij.psi.xml.XmlAttributeValue
import com.intellij.psi.xml.XmlTag
import com.intellij.usageView.UsageInfo
import com.intellij.usages.UsageTarget
import com.intellij.usages.UsageTargetUtil
import com.intellij.util.Processor
import fr.nereide.reference.common.EntityReference
import fr.nereide.reference.common.provider.EntityDefinitionDeclarationProvider
import fr.nereide.usage.EntityUsageTargetProvider

/**
 * Find usages and ctrl+click on entity names: one entity defined in an entitymodel, used twice in a widget
 * form, once in a view-entity, twice in groovy and once in java.
 */
// codenarc-disable DuplicateStringLiteral
class TestEntityUsages extends BaseUsageTestCase {

    private static final String FOO = 'FooEntity'
    private static final int FOO_USAGES = 6
    /* the widget form twice, the view-entity member-entity once, the groovy script twice, the java event once */
    private static final List<String> FOO_USAGE_FILES =
            ['FooForms.xml', 'entitymodel.xml', 'FooScript.groovy', 'FooEvents.java']

    void testCtrlClickOnTheEntityNameShowsItsUsages() {
        myFixture.configureByFile(ENTITY_MODEL)
        moveCaretTo(FOO)
        assert gtduOutcome() == GTDUOutcome.SU :
                "ctrl+click on an entity name must show its usages, got ${gtduOutcome()}"
    }

    void testCtrlClickOnAnEntityUsageGoesToTheDefinition() {
        myFixture.configureByFile(WIDGET_FILE)
        moveCaretTo(FOO)
        assert gtduOutcome() == GTDUOutcome.GTD :
                "ctrl+click on an entity usage must go to the definition, got ${gtduOutcome()}"
    }

    /**
     * A definition is a declaration, it carries no reference: a reference resolving to itself would make
     * ctrl+click navigate instead of showing the usages.
     */
    void testTheEntityNameCarriesNoReference() {
        myFixture.configureByFile(ENTITY_MODEL)
        moveCaretTo(FOO)
        assert TargetElementUtil.findReference(myFixture.editor, myFixture.caretOffset) == null
    }

    /**
     * The name is declared, which is what makes the platform take its "show usages" branch. The declaration
     * only exists on the name itself: a declaration answering for the whole entity tag would open the usages
     * popup on every ctrl+click inside the entity.
     */
    void testTheEntityNameIsTheOnlyDeclarationOfTheEntity() {
        myFixture.configureByFile(ENTITY_MODEL)
        moveCaretTo(FOO)
        PsiElement token = myFixture.file.findElementAt(myFixture.caretOffset)
        XmlAttributeValue value = PsiTreeUtil.getParentOfType(token, XmlAttributeValue)
        XmlAttribute attribute = PsiTreeUtil.getParentOfType(token, XmlAttribute)
        XmlTag tag = PsiTreeUtil.getParentOfType(token, XmlTag)
        EntityDefinitionDeclarationProvider provider = new EntityDefinitionDeclarationProvider()

        [token, value, attribute, tag].each { PsiElement element ->
            int offset = myFixture.caretOffset - element.textRange.startOffset
            assert provider.getDeclarations(element, offset).size() == 1 :
                    "${element.class.simpleName} must declare the entity name"
        }
        assertDeclarationIsAbsentOn(provider, tag.textRange.startOffset + 1, 'the entity tag name')
        assertDeclarationIsAbsentOn(provider, tag.getAttribute('entity-name').textRange.startOffset + 1,
                'the entity-name attribute name')
    }

    void testFindUsagesListsTheUsagesOfEveryLanguage() {
        myFixture.configureByFile(ENTITY_MODEL)
        List<UsageInfo> usages = myFixture.findUsages(definitionOf(FOO)) as List<UsageInfo>
        assert usages.size() == FOO_USAGES :
                "expected $FOO_USAGES usages but got ${usages.collect { UsageInfo usage -> usage.file?.name }}"
        assert (usages.collect { UsageInfo usage -> usage.file.name } as Set) == (FOO_USAGE_FILES as Set)
    }

    void testFindUsagesOfAnUnusedEntityIsEmpty() {
        myFixture.configureByFile(ENTITY_MODEL)
        assert myFixture.findUsages(definitionOf('BarEntity')).empty
    }

    /**
     * The platform handler is the one of the usages popup: no custom handler is needed, the references search
     * of the entity definition is enough.
     */
    void testThePlatformHandlerFindsTheUsages() {
        myFixture.configureByFile(ENTITY_MODEL)
        XmlAttributeValue definition = definitionOf(FOO)
        /* codenarc-disable UnnecessaryGetter */
        FindUsagesHandler handler = ((FindManagerBase) FindManager.getInstance(project)).findUsagesManager
        /* codenarc-enable UnnecessaryGetter */
                .getFindUsagesHandler(definition, OperationMode.USAGES_WITH_DEFAULT_OPTIONS)
        assert handler != null : 'the usages popup needs a handler for an entity name'

        List<UsageInfo> usages = []
        FindUsagesOptions options = handler.getFindUsagesOptions(null)
        assert options.isUsages
        Processor<UsageInfo> collect = { UsageInfo info -> usages << info; return true } as Processor<UsageInfo>
        handler.processElementUsages(definition, collect, options)
        assert usages.size() == FOO_USAGES :
                "expected $FOO_USAGES usages but got ${usages.collect { UsageInfo usage -> usage.file?.name }}"
    }

    /**
     * The word index also holds entity names that are not entity calls (a plain java string here): they are
     * not usages of the entity.
     */
    void testAnEntityNameOutsideAnEntityCallIsNotAUsage() {
        myFixture.configureByFile(ENTITY_MODEL)
        myFixture.addFileToProject('testComponent/script/org/ofbiz/FooLabel.java',
                'public class FooLabel {\n    private static final String LABEL = "FooEntity";\n}\n')
        List<UsageInfo> usages = myFixture.findUsages(definitionOf(FOO)) as List<UsageInfo>
        assert usages.size() == FOO_USAGES
        assert usages.every { UsageInfo usage -> usage.file.name != 'FooLabel.java' }
    }

    /**
     * The Find Usages action takes the target the platform gives it before looking for a reference at the
     * caret, and the entity name has none.
     */
    void testTheFindUsagesTargetIsTheDefinition() {
        myFixture.configureByFile(ENTITY_MODEL)
        moveCaretTo(FOO)
        UsageTarget[] targets = UsageTargetUtil.findUsageTargets(myFixture.editor, myFixture.file)
        assert targets.length == 1 : "expected one usage target but got ${targets.length}"
        assert targets[0].element.isEquivalentTo(definitionOf(FOO)) :
                "the usage target must be the entity definition, got ${targets[0].element.text}"
    }

    void testThereIsNoFindUsagesTargetOffTheEntityName() {
        myFixture.configureByFile(ENTITY_MODEL)
        XmlTag entityTag = entityTagOf(FOO)
        myFixture.editor.caretModel.moveToOffset(entityTag.textRange.startOffset + 1)
        assert new EntityUsageTargetProvider().getTargets(myFixture.editor, myFixture.file) == UsageTarget.EMPTY_ARRAY
    }

    /**
     * The usages popup only shows on the name: the rest of the entity tag keeps the default behaviour of the
     * caret, which is what a declaration answering for the whole tag breaks.
     */
    void testCtrlClickOffTheEntityNameDoesNotShowTheUsages() {
        myFixture.configureByFile(ENTITY_MODEL)
        XmlTag tag = entityTagOf(FOO)
        [tag.textRange.startOffset + 1, tag.getAttribute('entity-name').textRange.startOffset + 1].each { int offset ->
            myFixture.editor.caretModel.moveToOffset(offset)
            assert gtduOutcome() != GTDUOutcome.SU : "ctrl+click at offset $offset must not show the entity usages"
        }
    }

    /**
     * The name of the entity a relation points to is a usage, inside the entity body: the ctrl+click must go
     * to the definition of that entity, not show the usages of the entity the caret is in. A declaration
     * answering for the whole entity tag wins over the reference of the caret, because the platform keeps the
     * smallest range.
     */
    void testCtrlClickOnAnEntityOfTheBodyGoesToItsDefinition() {
        myFixture.configureByFile(ENTITY_MODEL)
        moveCaretIntoValue('rel-entity-name="GeoType"')
        assert TargetElementUtil.findReference(myFixture.editor, myFixture.caretOffset) != null :
                'the entity of a relation must keep its reference'
        assert gtduOutcome() == GTDUOutcome.GTD :
                "ctrl+click on the entity of a relation must go to its definition, got ${gtduOutcome()}"
    }

    /**
     * The plugin only answers on the entity name: elsewhere in the entity body the caret keeps the
     * declaration and the usage target it has without the plugin (the dom one of the field, for instance).
     */
    void testThePluginAnswersOnTheEntityNameOnly() {
        myFixture.configureByFile(ENTITY_MODEL)
        EntityDefinitionDeclarationProvider provider = new EntityDefinitionDeclarationProvider()
        ['rel-entity-name="GeoType"', 'name="geoId"'].each { String text ->
            moveCaretIntoValue(text)
            PsiElement leaf = myFixture.file.findElementAt(myFixture.caretOffset)
            assert provider.getDeclarations(leaf, myFixture.caretOffset - leaf.textRange.startOffset).empty :
                    "no declaration is expected on $text"
            UsageTarget[] targets = new EntityUsageTargetProvider().getTargets(myFixture.editor, myFixture.file)
            assert targets == UsageTarget.EMPTY_ARRAY : "no usage target is expected on $text"
        }
    }

    /**
     * Every usage resolves to the entity name definition, whatever its language: this is what the usages
     * search relies on, and what keeps ctrl+click on a usage going to the definition.
     */
    void testTheEntityUsageStillResolvesToTheDefinition() {
        [WIDGET_FILE, GROOVY_FILE, JAVA_FILE].each { String path ->
            myFixture.configureByFile(path)
            moveCaretTo(FOO)
            PsiReference reference = referenceAtCaret()
            assert reference instanceof EntityReference :
                    "$path: expected an entity reference, got ${reference.class}"
            assert reference.resolve().isEquivalentTo(definitionOf(FOO)) :
                    "$path: the usage must resolve to the definition"
        }
    }

    private void assertDeclarationIsAbsentOn(EntityDefinitionDeclarationProvider provider, int offset,
                                             String position) {
        PsiElement element = myFixture.file.findElementAt(offset)
        assert provider.getDeclarations(element, offset - element.textRange.startOffset).empty :
                "no declaration is expected on $position"
    }

    private PsiReference referenceAtCaret() {
        /* codenarc-disable UnnecessaryGetter */
        return myFixture.getReferenceAtCaretPositionWithAssertion()
        /* codenarc-enable UnnecessaryGetter */
    }

    private GTDUOutcome gtduOutcome() {
        /* codenarc-disable UnnecessaryGetter */
        return GotoDeclarationOrUsageHandler2.testGTDUOutcomeInNonBlockingReadAction(
                myFixture.editor, myFixture.file, myFixture.caretOffset)
        /* codenarc-enable UnnecessaryGetter */
    }

}
// codenarc-enable DuplicateStringLiteral
