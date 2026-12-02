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

import com.intellij.find.findUsages.FindUsagesOptions
import com.intellij.find.findUsages.PsiElement2UsageTargetAdapter
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiFile
import com.intellij.psi.xml.XmlAttributeValue
import com.intellij.usages.UsageTarget
import com.intellij.usages.UsageTargetProvider
import org.jetbrains.annotations.NotNull

/**
 * Part of the OFBiz plugin reference and navigation system.
 * Gives the Find Usages and Show Usages actions an entity, view-entity or service definition as their
 * target: those actions look for a reference at the caret, and such a name has none (it is a declaration),
 * so without this they would find nothing to search the usages of.
 */
class OfbizNameUsageTargetProvider implements UsageTargetProvider {

    @Override
    UsageTarget[] getTargets(@NotNull Editor editor, @NotNull PsiFile file) {
        XmlAttributeValue definition = OfbizNameSearch.definitionAtCaret(file, editor.caretModel.offset)
        if (definition == null) return UsageTarget.EMPTY_ARRAY
        return [new PsiElement2UsageTargetAdapter(definition, usageOptions(definition.project), true)] as UsageTarget[]
    }

    /**
     * The default options search the text occurrences only, and a name has none: its usages are references.
     */
    private static FindUsagesOptions usageOptions(Project project) {
        FindUsagesOptions options = new FindUsagesOptions(project)
        options.isUsages = true
        options.isSearchForTextOccurrences = false
        return options
    }

}
