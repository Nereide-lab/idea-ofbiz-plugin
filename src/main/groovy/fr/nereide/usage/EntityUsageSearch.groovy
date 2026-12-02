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
package fr.nereide.usage

import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiReference
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.PsiSearchHelper
import com.intellij.psi.search.SearchScope
import com.intellij.psi.search.TextOccurenceProcessor
import com.intellij.psi.search.UsageSearchContext
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.xml.XmlAttribute
import com.intellij.psi.xml.XmlAttributeValue
import com.intellij.psi.xml.XmlTag
import com.intellij.util.Processor
import fr.nereide.project.pattern.OfbizXmlPatterns
import fr.nereide.reference.common.EntityReference
import org.jetbrains.annotations.NotNull

/**
 * Part of the OFBiz plugin reference and navigation system.
 * The entity names: where a name is defined, and where it is used.
 *
 * An entity name is a plain word, in an xml attribute value as well as in a java or groovy string
 * literal, and every usage is backed by an [EntityReference] resolving to the entity-name attribute
 * value of the definition. So the word index locates every occurrence of the name, and the entity
 * references found on the occurrence are the usages.
 */
final class EntityUsageSearch {

    private static final String ENTITY_NAME_ATTR_NAME = 'entity-name'

    /**
     * The entity definition the caret is on, the definition being the entity-name attribute value of an
     * entity or view-entity tag.
     *
     * The caret must be on the name itself, and nowhere else: the platform walks the tree up from the caret
     * and keeps the declarations with the smallest range, so a provider answering for the whole entity tag
     * would both open the usages popup on every ctrl+click inside the entity and shadow the reference of the
     * entity name under the caret (an entity of a relation, for instance), which must navigate instead.
     *
     * @param element element the platform hands over (leaf token, attribute value, attribute or tag)
     * @param offsetInElement caret offset, relative to the given element
     * @return the entity-name attribute value, or null when the caret is not on an entity name
     */
    static XmlAttributeValue definitionAt(PsiElement element, int offsetInElement) {
        if (element == null || !element.valid) return null
        XmlAttributeValue definition = entityNameValue(element)
        if (definition == null || !OfbizXmlPatterns.ENTITY_OR_VIEW_DEFINITION.accepts(definition)) return null
        TextRange nameRange = definition.textRange
        int caretOffset = element.textRange.startOffset + Math.max(offsetInElement, 0)
        // the end offset is included: the platform also hands the element to the left of the caret over,
        // with an offset of its text length
        return caretOffset >= nameRange.startOffset && caretOffset <= nameRange.endOffset ? definition : null
    }

    /**
     * The entity definition the caret is on, in the given file.
     */
    static XmlAttributeValue definitionAt(@NotNull PsiFile file, int offsetInFile) {
        PsiElement leaf = file.findElementAt(offsetInFile)
        return leaf == null ? null : definitionAt(leaf, offsetInFile - leaf.textRange.startOffset)
    }

    /**
     * The entity definition the given element belongs to, whatever part of the definition tag it is: used
     * when searching usages, where the caller may hand over the value, a token inside it, its attribute or
     * its tag, and where there is no caret to be precise about.
     *
     * @return the entity-name attribute value of an entity or view-entity tag, or null
     */
    static XmlAttributeValue definition(PsiElement element) {
        if (element == null || !element.valid) return null
        PsiElement current = element
        while (current != null && !(current instanceof PsiFile)) {
            XmlAttributeValue definition = entityNameValue(current)
            if (definition != null && OfbizXmlPatterns.ENTITY_OR_VIEW_DEFINITION.accepts(definition)) return definition
            current = current.parent
        }
        return null
    }

    /**
     * Feeds the consumer with every usage of the given definition: its xml, java and groovy references,
     * whatever the scope of the caller (usages of an entity are project wide by nature).
     *
     * The definition itself is not one of its usages, and each usage is reported once.
     *
     * @return false when the consumer asked to stop
     */
    static boolean forEachUsage(XmlAttributeValue definition, SearchScope scope,
                                Processor<? super PsiReference> consumer) {
        String name = definition.value
        if (!name) return true
        SearchScope widenedScope = scope instanceof GlobalSearchScope ?
                scope : GlobalSearchScope.projectScope(definition.project)
        Set<PsiElement> reported = [] as Set
        TextOccurenceProcessor occurrences = { PsiElement occurrence, int offsetInOccurrence ->
            int offsetInFile = occurrence.textRange.startOffset + offsetInOccurrence
            PsiElement current = occurrence
            // the index gives the token holding the name: the reference may sit on it or on a parent
            while (current != null && !(current instanceof PsiFile) &&
                    current.textRange.containsOffset(offsetInFile)) {
                for (PsiReference reference : current.references) {
                    if (!(reference instanceof EntityReference) || reference.value != name) continue
                    if (PsiTreeUtil.isAncestor(definition, reference.element, false)) continue
                    if (!reported.add(reference.element)) continue
                    if (!consumer.process(reference)) return false
                }
                current = current.parent
            }
            return true
        } as TextOccurenceProcessor
        return PsiSearchHelper.getInstance(definition.project)
                .processElementsWithWord(occurrences, widenedScope, name, UsageSearchContext.ANY, true)
    }

    /**
     * The entity-name attribute value the given element is in or is, without telling whether it defines an
     * entity: the element may as well be a usage (a widget form entity-name attribute, for instance).
     */
    private static XmlAttributeValue entityNameValue(PsiElement element) {
        if (element instanceof XmlAttributeValue) return element as XmlAttributeValue
        XmlAttributeValue parentValue = PsiTreeUtil.getParentOfType(element, XmlAttributeValue, false)
        if (parentValue != null) return parentValue
        XmlAttribute attribute = PsiTreeUtil.getParentOfType(element, XmlAttribute, false)
        if (attribute != null) return attribute.valueElement
        return PsiTreeUtil.getParentOfType(element, XmlTag, false)?.getAttribute(ENTITY_NAME_ATTR_NAME)?.valueElement
    }

}
