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

import com.intellij.openapi.application.QueryExecutorBase
import com.intellij.psi.PsiReference
import com.intellij.psi.search.searches.ReferencesSearch
import com.intellij.psi.xml.XmlAttributeValue
import com.intellij.util.Processor
import org.jetbrains.annotations.NotNull

/**
 * Part of the OFBiz plugin reference and navigation system.
 * Answers the references searches running on an entity definition: the usages view, the usages popup and
 * the highlighting of the usages.
 *
 * The platform cannot search an xml attribute value by itself, it only searches the references of a named
 * element or of a file, so an entity definition has no reference searcher without this one.
 */
class EntityUsageSearcher extends QueryExecutorBase<PsiReference, ReferencesSearch.SearchParameters> {

    EntityUsageSearcher() {
        // references search gives the read action
        super(true)
    }

    @Override
    void processQuery(@NotNull ReferencesSearch.SearchParameters parameters,
                      @NotNull Processor<? super PsiReference> consumer) {
        XmlAttributeValue definition = EntityUsageSearch.definition(parameters.elementToSearch)
        if (definition == null) return
        EntityUsageSearch.forEachUsage(definition, parameters.effectiveSearchScope, consumer)
    }

}
