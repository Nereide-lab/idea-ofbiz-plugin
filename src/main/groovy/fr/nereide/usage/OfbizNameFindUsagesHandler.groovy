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
import com.intellij.psi.xml.XmlAttributeValue

/**
 * Part of the OFBiz plugin reference and navigation system.
 * Find usages handler of an entity, view-entity or service name definition.
 *
 * The searched element is the definition attribute value, so the default implementation of the handler
 * searches the references of the name, which [OfbizNameUsageSearcher] answers, instead of the references of
 * the attribute the name is written in.
 */
class OfbizNameFindUsagesHandler extends FindUsagesHandler {

    OfbizNameFindUsagesHandler(XmlAttributeValue definition) {
        super(definition)
    }

}
