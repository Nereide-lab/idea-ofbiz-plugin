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
package fr.nereide.reference.common

import com.intellij.model.Symbol
import com.intellij.model.psi.PsiSymbolDeclaration
import com.intellij.model.psi.PsiSymbolService
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.xml.XmlAttributeValue

/**
 * Declares an entity or view-entity name as a symbol: the platform does not declare an attribute value, so
 * without this the ctrl+click on an entity name would not find anything to show the usages of.
 *
 * The symbol always points to the definition attribute value, which is what the usages resolve to and what
 * the usages view can describe. The declaring element is the element the provider was called with (a token,
 * the attribute value, the attribute or the tag holding the name), because the platform keeps the
 * declarations of the element it is querying only.
 */
class EntityDefinitionDeclaration implements PsiSymbolDeclaration {

    private final PsiElement declaringElement
    private final XmlAttributeValue definition
    private final TextRange rangeInDeclaringElement

    EntityDefinitionDeclaration(PsiElement declaringElement, XmlAttributeValue definition, int offsetInElement) {
        this.declaringElement = declaringElement
        this.definition = definition
        // the smallest range containing the caret is kept, so a one character range wins over the other
        // providers declaring the whole element (the dom one, for instance)
        int lastOffset = Math.max(declaringElement.textLength - 1, 0)
        this.rangeInDeclaringElement = TextRange.from(Math.min(Math.max(offsetInElement, 0), lastOffset), 1)
    }

    @Override
    PsiElement getDeclaringElement() {
        return this.declaringElement
    }

    @Override
    TextRange getRangeInDeclaringElement() {
        return this.rangeInDeclaringElement
    }

    @Override
    Symbol getSymbol() {
        return PsiSymbolService.instance.asSymbol(this.definition)
    }

}
