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
import com.intellij.patterns.XmlAttributeValuePattern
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
import fr.nereide.reference.common.ServiceReference

/**
 * Part of the OFBiz plugin reference and navigation system.
 * The names the plugin declares and searches the usages of: the name of an entity or view-entity, and the
 * name of a service. One instance per kind of name, the handling being the same for all of them.
 *
 * A name is a plain word, in an xml attribute value as well as in a java or groovy string literal, and each
 * usage is backed by a reference of the same value resolving to the definition attribute value, so the word
 * index locates every occurrence of the name and the references found on the occurrence are the usages.
 */
final class OfbizNameSearch {

    static final OfbizNameSearch ENTITY =
            new OfbizNameSearch(OfbizXmlPatterns.ENTITY_OR_VIEW_DEFINITION, EntityReference)
    static final OfbizNameSearch SERVICE =
            new OfbizNameSearch(OfbizXmlPatterns.SERVICE_DEFINITION, ServiceReference)

    /** The kinds of name the plugin knows about. */
    static final List<OfbizNameSearch> ALL = [ENTITY, SERVICE].asImmutable()

    private final XmlAttributeValuePattern definitionPattern
    private final Class<? extends PsiReference> referenceType

    private OfbizNameSearch(XmlAttributeValuePattern definitionPattern, Class<? extends PsiReference> referenceType) {
        this.definitionPattern = definitionPattern
        this.referenceType = referenceType
    }

    /**
     * The definition the caret is on, whatever the kind of name.
     *
     * The caret must be on the name itself, and nowhere else: the platform walks the tree up from the caret
     * and keeps the declarations with the smallest range, so answering for a whole definition tag would both
     * open the usages popup on every ctrl+click inside it and shadow the reference of the name under the
     * caret (the name of a relation, for instance), which must navigate instead.
     *
     * @param element element the platform hands over (leaf token, attribute value, attribute or tag)
     * @param offsetInElement caret offset, relative to the given element
     * @return the name attribute value of a definition, or null when the caret is not on a name
     */
    static XmlAttributeValue definitionAtCaret(PsiElement element, int offsetInElement) {
        if (element == null || !element.valid) return null
        int caretOffset = element.textRange.startOffset + Math.max(offsetInElement, 0)
        for (OfbizNameSearch search : ALL) {
            XmlAttributeValue definition = search.definition(element)
            if (definition == null) continue
            TextRange nameRange = definition.textRange
            // the end offset is included: the platform also hands the element to the left of the caret
            // over, with an offset of its text length
            if (caretOffset >= nameRange.startOffset && caretOffset <= nameRange.endOffset) return definition
        }
        return null
    }

    /**
     * The definition the caret is on, in the given file.
     */
    static XmlAttributeValue definitionAtCaret(PsiFile file, int offsetInFile) {
        PsiElement leaf = file.findElementAt(offsetInFile)
        return leaf == null ? null : definitionAtCaret(leaf, offsetInFile - leaf.textRange.startOffset)
    }

    /**
     * The definition of the given name, whatever the kind of name.
     *
     * @return the name attribute value of a definition, or null
     */
    static XmlAttributeValue definitionOf(PsiElement element) {
        for (OfbizNameSearch search : ALL) {
            XmlAttributeValue definition = search.definition(element)
            if (definition != null) return definition
        }
        return null
    }

    /**
     * The definition the given element belongs to, whatever part of the definition tag it is: used when
     * searching the usages, where the caller may hand over the name value, a token inside it, its attribute
     * or its tag, and where there is no caret to be precise about.
     *
     * @return the name attribute value of a definition, or null
     */
    XmlAttributeValue definition(PsiElement element) {
        PsiElement current = navigationElementOf(element)
        while (current != null && !(current instanceof PsiFile)) {
            XmlAttributeValue definition = definitionValue(current)
            if (definition != null) return definition
            current = current.parent
        }
        return null
    }

    /**
     * Feeds the consumer with every usage of the given definition: the xml, java and groovy references of
     * its name, whatever the scope of the caller (usages of a name are project wide by nature).
     *
     * The definition itself is not one of its usages, and each usage is reported once.
     *
     * @return false when the consumer asked to stop
     */
    boolean forEachUsage(XmlAttributeValue definition, SearchScope scope,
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
                    if (!referenceType.isInstance(reference) || reference.value != name) continue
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
     * The platform hands the dom element of a definition tag over when it declares the name: that element is
     * not part of the tree, its navigation element is the attribute value the name is written in.
     */
    private static PsiElement navigationElementOf(PsiElement element) {
        if (element == null || !element.valid) return null
        PsiElement navigation = element.navigationElement
        return navigation != null ? navigation : element
    }

    /**
     * The name the given element is in or is, without telling whether it defines anything: the element may
     * as well be a usage (a widget form entity-name attribute, for instance).
     */
    private XmlAttributeValue definitionValue(PsiElement element) {
        if (element == null || !element.valid) return null
        XmlAttributeValue value = element instanceof XmlAttributeValue ? element :
                PsiTreeUtil.getParentOfType(element, XmlAttributeValue, false)
        if (value != null) return accepts(value) ? value : null
        XmlAttribute attribute = PsiTreeUtil.getParentOfType(element, XmlAttribute, false)
        if (attribute != null) return accepts(attribute.valueElement) ? attribute.valueElement : null
        // the caret on the definition tag itself: its name is the definition
        XmlTag tag = PsiTreeUtil.getParentOfType(element, XmlTag, false)
        if (tag == null) return null
        return tag.attributes.findResult { XmlAttribute tagAttribute ->
            accepts(tagAttribute.valueElement) ? tagAttribute.valueElement : null
        }
    }

    private boolean accepts(XmlAttributeValue value) {
        return value != null && definitionPattern.accepts(value)
    }

}
