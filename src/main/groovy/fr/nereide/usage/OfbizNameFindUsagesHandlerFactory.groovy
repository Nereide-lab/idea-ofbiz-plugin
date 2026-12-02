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

import com.intellij.find.findUsages.FindUsagesHandler
import com.intellij.find.findUsages.FindUsagesHandlerFactory
import com.intellij.psi.PsiElement
import com.intellij.psi.xml.XmlAttributeValue
import fr.nereide.project.PluginActivator

/**
 * Part of the OFBiz plugin reference and navigation system.
 * Gives the usages popup and the usages view of an entity, view-entity or service name the handler of the
 * name itself.
 *
 * The name is declared by the dom model of its file, so the platform hands the dom element of the tag over
 * (the factories of the platform claim it and search the references of the attribute, which are the xml ones
 * only): this factory answers first and always works on the definition attribute value.
 */
class OfbizNameFindUsagesHandlerFactory extends FindUsagesHandlerFactory {

    /* codenarc-disable UnusedMethodParameter */

    @Override
    boolean canFindUsages(PsiElement element) {
        if (element == null || !element.valid) return false
        if (PluginActivator.getInstance(element.project).inactive) return false
        return OfbizNameSearch.definitionOf(element) != null
    }

    @Override
    FindUsagesHandler createFindUsagesHandler(PsiElement element, boolean forHighlightUsages) {
        /* codenarc-enable UnusedMethodParameter */
        XmlAttributeValue definition = OfbizNameSearch.definitionOf(element)
        return definition != null ? new OfbizNameFindUsagesHandler(definition) : null
    }

}
