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
package fr.nereide.findusage.search

import com.intellij.openapi.application.QueryExecutorBase
import com.intellij.openapi.diagnostic.Logger
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiJavaFile
import com.intellij.psi.PsiReference
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.PsiSearchHelper
import com.intellij.psi.search.SearchScope
import com.intellij.psi.search.UsageSearchContext
import com.intellij.psi.search.searches.ReferencesSearch
import com.intellij.psi.xml.XmlAttributeValue
import com.intellij.util.Processor
import fr.nereide.reference.common.EntityReference
import org.jetbrains.annotations.NotNull
import org.jetbrains.plugins.groovy.lang.psi.GroovyFile

class EntityReferencesSearch extends QueryExecutorBase<PsiReference, ReferencesSearch.SearchParameters> {

    private static final Logger LOG = Logger.getInstance(EntityReferencesSearch)

    EntityReferencesSearch() {
        super(true)
    }

    @Override
    void processQuery(
            @NotNull ReferencesSearch.SearchParameters params,
            @NotNull Processor<? super PsiReference> consumer) {

        PsiElement target = params.elementToSearch

        // On ne traite que les définitions d'entité
        if (!(target instanceof XmlAttributeValue)) return
        String entityName = (target as XmlAttributeValue).value
        if (!entityName) return
        // TODO pattern

        // Cherche le mot exact dans tout le scope

//        SearchScope scope = params.effectiveSearchScope
        SearchScope scope = GlobalSearchScope.allScope(target.project)
        PsiSearchHelper.getInstance(target.project)
                .processElementsWithWord(
                        { PsiElement element, int offsetInElement ->
                            List<PsiElement> candidates = [element, element.parent, element.parent?.parent]
                                    .findAll { it != null }
                            candidates.each { PsiElement candidate ->
                                candidate.references.each { PsiReference ref ->
                                    if (ref instanceof EntityReference && ref.resolve() == target) {
                                        consumer.process(ref)
                                    }
                                }
                            }
                            return true
                        },
                        scope,
                        entityName,          // le mot à chercher dans l'index
                        UsageSearchContext.ANY,
                        true                 // case sensitive
                )
    }
}
