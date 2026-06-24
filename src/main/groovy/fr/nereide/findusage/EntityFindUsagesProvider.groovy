/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * 'License') you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * 'AS IS' BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package fr.nereide.findusage

import com.intellij.lang.HelpID
import com.intellij.lang.cacheBuilder.WordsScanner
import com.intellij.lang.findUsages.FindUsagesProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.xml.XmlAttribute
import com.intellij.psi.xml.XmlAttributeValue
import org.jetbrains.annotations.NotNull

class EntityFindUsagesProvider implements FindUsagesProvider {

    boolean canFindUsagesFor(@NotNull PsiElement psiElement) {
        // L'élément cible : le XmlAttributeValue de entity-name dans ta définition
        if (!(psiElement instanceof XmlAttributeValue)) return false
        PsiElement parent = psiElement.parent // XmlAttribute

        boolean b = parent instanceof XmlAttribute && (parent as XmlAttribute).name == 'entity-name'
        return b

        // TODO: passer par un pattern
    }

    String getDescriptiveName(@NotNull PsiElement element) {
        return (element as XmlAttributeValue).value
    }

    String getNodeText(@NotNull PsiElement element, boolean useFullName) {
        return (element as XmlAttributeValue).value
    }

    String getType(@NotNull PsiElement element) {
        return "OFBiz Entity"
    }

    WordsScanner getWordsScanner() {
        return null
    }

    String getHelpId(@NotNull PsiElement psiElement) {
        return HelpID.FIND_OTHER_USAGES
    }

}
