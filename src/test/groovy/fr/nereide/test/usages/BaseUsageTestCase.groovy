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

import com.intellij.codeInsight.navigation.actions.GotoDeclarationOrUsageHandler2
import com.intellij.codeInsight.navigation.actions.GotoDeclarationOrUsageHandler2.GTDUOutcome
import com.intellij.ide.DataManager
import com.intellij.model.Symbol
import com.intellij.model.psi.PsiSymbolDeclaration
import com.intellij.model.psi.PsiSymbolService
import com.intellij.model.psi.impl.Declarations
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiReference
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlAttributeValue
import com.intellij.psi.xml.XmlTag
import fr.nereide.project.OfbizProjectHelper
import fr.nereide.test.BaseOfbizPluginTestCase
import org.junit.Ignore

/**
 * Base class for the entity usages tests
 */
@Ignore('Setup class, No tests here')
class BaseUsageTestCase extends BaseOfbizPluginTestCase {

    protected static final String ENTITY_MODEL = 'testComponent/entitydef/entitymodel.xml'
    protected static final String WIDGET_FILE = 'testComponent/widget/FooForms.xml'
    protected static final String GROOVY_FILE = 'testComponent/groovyScripts/FooScript.groovy'
    protected static final String JAVA_FILE = 'testComponent/script/org/ofbiz/FooEvents.java'
    protected static final String SERVICE_DEF = 'testComponent/servicedef/services.xml'
    protected static final String SCREEN_FILE = 'testComponent/widget/FooScreens.xml'
    protected static final String CONTROLLER_FILE = 'testComponent/webapp/testComponent/WEB-INF/controller.xml'

    @Override
    protected String getTestDataPath() {
        return 'src/test/resources/testData/usages'
    }

    @Override
    protected void setUp() {
        super.setUp()
        myFixture.copyDirectoryToProject('assets', '')
    }

    /**
     * Moves the caret on the first occurrence of the given text in the current file
     */
    protected void moveCaretTo(String text) {
        /* codenarc-disable UnnecessaryGetter */
        int offset = myFixture.file.text.indexOf(text)
        /* codenarc-enable UnnecessaryGetter */
        assert offset > 0 : "Text $text not found in ${myFixture.file.name}"
        myFixture.editor.caretModel.moveToOffset(offset)
    }

    /**
     * Moves the caret on the second character of the value of the first occurrence of the given attribute
     */
    protected void moveCaretIntoValue(String attributeText) {
        /* codenarc-disable UnnecessaryGetter */
        int offset = myFixture.file.text.indexOf(attributeText)
        /* codenarc-enable UnnecessaryGetter */
        assert offset > 0 : "Text $attributeText not found in ${myFixture.file.name}"
        // the first character after the opening quote: the value is not quoted empty in the test files
        myFixture.editor.caretModel.moveToOffset(offset + attributeText.indexOf('"') + 2)
    }

    /**
     * @return the entity-name attribute value of the definition of the given entity
     */
    protected XmlAttributeValue definitionOf(String entityName) {
        return OfbizProjectHelper.getInstance(project).getEntity(entityName).entityName.xmlAttributeValue
    }

    /**
     * @return the name attribute value of the definition of the given service
     */
    protected XmlAttributeValue serviceDefinitionOf(String serviceName) {
        return OfbizProjectHelper.getInstance(project).getService(serviceName).name.xmlAttributeValue
    }

    /**
     * @return the entity tag defining the given entity in the current file
     */
    protected XmlTag entityTagOf(String entityName) {
        return PsiTreeUtil.findChildrenOfType(myFixture.file, XmlTag)
                .find { XmlTag tag -> tag.getAttributeValue('entity-name') == entityName }
    }

    /**
     * @return the branch the ctrl+click takes at the caret: GTDUOutcome.SU for the usages popup
     */
    protected GTDUOutcome gtduOutcome() {
        /* codenarc-disable UnnecessaryGetter */
        return GotoDeclarationOrUsageHandler2.testGTDUOutcomeInNonBlockingReadAction(
                myFixture.editor, myFixture.file, myFixture.caretOffset)
        /* codenarc-enable UnnecessaryGetter */
    }

    /**
     * @return the reference the platform finds at the caret
     */
    protected PsiReference referenceAtCaret() {
        /* codenarc-disable UnnecessaryGetter */
        return myFixture.getReferenceAtCaretPositionWithAssertion()
        /* codenarc-enable UnnecessaryGetter */
    }

    /**
     * Asserts the platform sees the given name definition as its one and only target at the caret: several
     * targets would make it ask which one to search the usages of.
     */
    protected void assertTheOnlyTargetIs(XmlAttributeValue definition) {
        Collection<Symbol> symbols = symbolsAtCaret()
        assert symbols.size() == 1 : "expected one target but got ${symbols.size()}"
        assert PsiSymbolService.instance.extractElementFromSymbol(symbols.first())
                .navigationElement.isEquivalentTo(definition)
    }

    /**
     * Asserts the declaration the platform keeps at the caret covers the whole name and not only the caret
     * offset: it describes the searched name, in the usages popup and in the ctrl+hover highlight.
     */
    protected void assertTheDeclarationCoversTheName(XmlAttributeValue definition) {
        PsiElement element = myFixture.file.findElementAt(myFixture.caretOffset)
        Collection<PsiSymbolDeclaration> declarations =
                Declarations.allDeclarationsInElement(element)
        assert declarations.size() == 1 : "expected one declaration but got ${declarations.size()}"
        TextRange range = declarations.first().rangeInDeclaringElement
        assert range.substring(element.text) == definition.value :
                "the declaration must cover '${definition.value}' but covers '${range.substring(element.text)}'"
    }

    private Collection<Symbol> symbolsAtCaret() {
        /* codenarc-disable UnnecessaryGetter */
        DataContext dataContext = DataManager.getInstance().getDataContext(myFixture.editor.component)
        /* codenarc-enable UnnecessaryGetter */
        return dataContext.getData(CommonDataKeys.SYMBOLS) ?: []
    }

    /**
     * Asserts the platform declares nothing at the given position: a declaration there would turn the
     * ctrl+click into a usages popup instead of the default navigation.
     */
    protected void assertNoDeclarationOn(int offset, String position) {
        PsiElement element = myFixture.file.findElementAt(offset)
        int offsetInElement = offset - element.textRange.startOffset
        Collection<PsiSymbolDeclaration> declarations = Declarations.allDeclarationsInElement(element)
                .findAll { PsiSymbolDeclaration declaration ->
                    declaration.rangeInDeclaringElement.containsOffset(offsetInElement)
                }
        assert declarations.empty : "no declaration is expected on $position"
    }

}
