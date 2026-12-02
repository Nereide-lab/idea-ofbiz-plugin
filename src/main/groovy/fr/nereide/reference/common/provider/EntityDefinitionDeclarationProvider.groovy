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
package fr.nereide.reference.common.provider

import com.intellij.model.psi.PsiSymbolDeclaration
import com.intellij.model.psi.PsiSymbolDeclarationProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.xml.XmlAttributeValue
import fr.nereide.project.PluginActivator
import fr.nereide.reference.common.EntityDefinitionDeclaration
import fr.nereide.usage.EntityUsageSearch

/**
 * Part of the OFBiz plugin reference and navigation system.
 * Declares the entity and view-entity names, which is what makes the ctrl+click on an entity name show its
 * usages instead of navigating: with a declaration and no reference at the caret, the platform takes its
 * "show usages" branch.
 */
class EntityDefinitionDeclarationProvider implements PsiSymbolDeclarationProvider {

    @Override
    Collection<PsiSymbolDeclaration> getDeclarations(PsiElement element, int offsetInElement) {
        if (PluginActivator.getInstance(element.project).inactive) return []
        XmlAttributeValue definition = EntityUsageSearch.definitionAt(element, offsetInElement)
        return definition != null ? [new EntityDefinitionDeclaration(element, definition, offsetInElement)] : []
    }

}
