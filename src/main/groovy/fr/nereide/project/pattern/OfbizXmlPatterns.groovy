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
package fr.nereide.project.pattern

import static com.intellij.patterns.PlatformPatterns.psiElement
import static com.intellij.patterns.StandardPatterns.string
import static com.intellij.patterns.XmlNamedElementPattern.XmlAttributePattern
import static com.intellij.patterns.XmlPatterns.xmlAttribute
import static com.intellij.patterns.XmlPatterns.xmlAttributeValue
import static com.intellij.patterns.XmlPatterns.xmlFile
import static com.intellij.patterns.XmlPatterns.xmlTag
import static com.intellij.patterns.XmlTagPattern.Capture
import static fr.nereide.dom.filedesc.CompoundFileDescription.FORM_NS_PREFIX
import static fr.nereide.dom.filedesc.CompoundFileDescription.FORM_NS_URL
import static fr.nereide.dom.filedesc.CompoundFileDescription.MENU_NS_PREFIX
import static fr.nereide.dom.filedesc.CompoundFileDescription.MENU_NS_URL
import static fr.nereide.dom.filedesc.CompoundFileDescription.SCREEN_NS_PREFIX
import static fr.nereide.dom.filedesc.CompoundFileDescription.SCREEN_NS_URL
import static fr.nereide.dom.filedesc.CompoundFileDescription.SITE_CONF_NS_PREFIX
import static fr.nereide.dom.filedesc.CompoundFileDescription.SITE_CONF_NS_URL

import com.intellij.patterns.PsiElementPattern
import com.intellij.patterns.XmlAttributeValuePattern
import com.intellij.patterns.XmlFilePattern
import com.intellij.patterns.XmlTagPattern

/**
 * Psi patterns for xml structures in plugin
 */
class OfbizXmlPatterns {

    public static final String NAME = 'name'
    public static final String SERVICE = 'service'
    public static final String ALIAS = 'alias'
    public static final String ENT_ALIAS = 'entity-alias'
    public static final String ENGINE = 'engine'
    public static final String V_LINK = 'view-link'
    public static final String SCREEN = 'screen'
    public static final String TYPE = 'type'
    public static final String JAVA = 'java'
    public static final String LOCATION = 'location'
    public static final String FORM = 'form'
    public static final String GROUP = 'group'
    public static final String PAGE = 'page'
    public static final String INVOKE = 'invoke'
    public static final String DYNAMIC_START = '${'
    public static final String VALUE = 'value'

    //============================================
    //       PATTERNS
    //============================================
    public static final XmlAttributeValuePattern URI_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(
                    targetAttr().withParent(xmlTag().andOr(
                            formTag(), formTagWithFormNs(),
                            linkTag(), linkTagInFormNs(), linkTagInScreenNs(), linkTagInMenuNs(),
                            hyperlinkTag(), hyperlinkTagInFormNs()
                    ))),
            xmlAttributeValue().withParent(targetFormNameAttr().withParent(xmlTag().andOr(
                    lookupTag(), lookupTagInFormNs())
            )),
    )

    public static final XmlAttributeValuePattern RESPONSE_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(valueAttr().withParent(responseTagInSiteConfNs())),
            xmlAttributeValue().withParent(valueAttr().withParent(responseTag()))
    )

    public static final XmlAttributeValuePattern ENTITY_OR_VIEW_CALL = xmlAttributeValue()
            .withParent(xmlAttribute().withName('entity', 'entity-name', 'default-entity-name', 'rel-entity-name'))

    /* codenarc-disable DuplicateStringLiteral */
    /**
     * entity-name value of an entity or view-entity tag: the definition of the entity. An extend-entity
     * references the entity it extends, so it is a usage, not a definition.
     */
    public static final XmlAttributeValuePattern ENTITY_OR_VIEW_DEFINITION = xmlAttributeValue()
            .withParent(xmlAttribute().withName('entity-name')
                    .withParent(xmlTag().withName('entity', 'view-entity')))

    /**
     * ENTITY_OR_VIEW_CALL minus the definitions: a definition is a declaration, it carries no reference to
     * itself. Without this, the ctrl+click on an entity name would navigate to the name itself instead of
     * showing its usages.
     */
    public static final XmlAttributeValuePattern ENTITY_OR_VIEW_REFERENCE =
            ENTITY_OR_VIEW_CALL.andNot(ENTITY_OR_VIEW_DEFINITION)
    /* codenarc-enable DuplicateStringLiteral */

    public static final XmlAttributeValuePattern SERVICE_DEF_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(serviceLikeAttr()),
            xmlAttributeValue().withParent(invokeAttr().withParent(eventTag().withChild(serviceTypeAttrValue()))),
            xmlAttributeValue().withParent(invokeAttr().withParent(eventTagInSiteConfNs()
                    .withChild(serviceTypeAttrValue()))),
            xmlAttributeValue().withParent(nameAttr().withParent(
                    invokeTag().withParent(groupTag().withParent(serviceTag().withChild(groupEngineAttrValue())))))
    )

    /* codenarc-disable DuplicateStringLiteral */
    /**
     * name value of a service tag of a servicedef file: the definition of the service
     */
    public static final XmlAttributeValuePattern SERVICE_DEFINITION = xmlAttributeValue()
            .withParent(xmlAttribute().withName(NAME)
                    .withParent(xmlTag().withName(SERVICE).withParent(xmlTag().withName('services'))))

    /**
     * SERVICE_DEF_CALL minus the definitions: a definition is a declaration, it carries no reference to
     * itself. Without this, the ctrl+click on a service name would navigate to the name itself instead of
     * showing its usages.
     */
    public static final XmlAttributeValuePattern SERVICE_DEF_REFERENCE =
            SERVICE_DEF_CALL.andNot(SERVICE_DEFINITION)
    /* codenarc-enable DuplicateStringLiteral */

    public static final XmlAttributeValuePattern JAVA_EVENT_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(invokeAttr().withParent(eventTag().withChild(javaTypeAttrValue()))),
            xmlAttributeValue().withParent(invokeAttr().withParent(eventTagInSiteConfNs()
                    .withChild(javaTypeAttrValue()))),
            xmlAttributeValue().withParent(invokeAttr().withParent(serviceTag().withChild(javaEngineAttrValue())))
    )

    public static final XmlAttributeValuePattern LABEL_CALL = xmlAttributeValue().withParent(
            xmlAttribute().withValue(string().startsWith('${uiLabelMap.'))
    )

    public static final XmlAttributeValuePattern FORM_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(nameAttr().withParent(includeFormTag())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(extendsAttr().withParent(formTag())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(nameAttr().withParent(includeFormTagInFormNs())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(nameAttr().withParent(formTagInScreenNs())).andNot(dynamicElement()),
    )

    public static final XmlAttributeValuePattern GRID_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(nameAttr().withParent(includeGridTag())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(extendsAttr().withParent(gridTag())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(nameAttr().withParent(gridTagInFormNs())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(nameAttr().withParent(gridTagInScreenNs())).andNot(dynamicElement())
    )

    public static final XmlAttributeValuePattern MENU_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(navigationMenuNameAttr().withParent(screenletTag())),
            xmlAttributeValue().withParent(nameAttr().withParent(includeMenuTag())),
            xmlAttributeValue().withParent(nameAttr().withParent(includeMenuInScreenNs())),
            xmlAttributeValue().withParent(nameAttr().withParent(includeMenuInFormNs())
            )
    )

    public static final XmlAttributeValuePattern FILE_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(
                    xmlAttribute().withName('entity-xml-url', 'xml-resource', 'extends-resource',
                            'resourceValue', 'resource', 'template', PAGE, LOCATION, 'image-location',
                            'component-location', 'fallback-location', 'default-fallback-location',
                            'default-location', 'path')
            ).andNot(dynamicElement()),
            xmlAttributeValue().withParent(xmlAttribute().withName(VALUE)
                    .withParent(xmlTag().withName('property'))
            ).andNot(dynamicElement())
    )

    public static final XmlAttributeValuePattern SCREEN_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(pageAttr().withParent(viewMapTag().withChild(typeScreenAttrValue()))),
            xmlAttributeValue().withParent(pageAttr().withParent(viewMapInSiteConfNs()
                    .withChild(typeScreenAttrValue()))),
            xmlAttributeValue().withParent(nameAttr().withParent(decoratorScreenTag())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(nameAttr().withParent(includeScreenTag()))
                    .andNot(dynamicElement())
                    .andNot(xmlAttributeValue().withParent(nameAttr().withParent(withDynamicLocation()))),
            xmlAttributeValue().withParent(nameAttr().withParent(includeScreenInScreenNs())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(nameAttr().withParent(includeScreenInFormNs())).andNot(dynamicElement()),
            xmlAttributeValue().withParent(nameAttr().withParent(decoratorScreenTagInScreenNs()))
                    .andNot(dynamicElement())
    )

    public static final XmlAttributeValuePattern GROOVY_SERVICE_METHOD = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(invokeAttr().withParent(serviceTag().withChild(groovyEngineAttrValue())))
    )

    public static final XmlAttributeValuePattern DATASOURCE_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(xmlAttribute().withName('datasource-name'))
    )

    public static final XmlAttributeValuePattern SERVICE_ENGINE_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(xmlAttribute().withName(ENGINE).withParent(xmlTag().withName(SERVICE)))
    )

    public static final XmlAttributeValuePattern ENTITY_FIELD_CALL = xmlAttributeValue().andOr(
            xmlAttributeValue().inside(nameAttr().withParent(aliasTag()))
                    .andNot(xmlAttributeValue().inside(nameAttr().withParent(aliasTag().withChild(fieldAttr())))),
            xmlAttributeValue().inside(fieldAttr().withParent(aliasTag())),
            xmlAttributeValue().inside(fieldNameAttr().inside(keyMapTag().inside(viewLinkTag()))),
            xmlAttributeValue().inside(relFieldNameAttr().inside(keyMapTag()))
    )

    public static final PsiElementPattern ENTITY_TAG_CALL = psiElement()
            .afterLeaf('<')
            .inside(entityEngineXmlTag().inside(entityEngineXmlFile()))

    public static final XmlAttributePattern ENTITY_FIELD_IN_DATALOAD = xmlAttribute()
            .inside(xmlTag().withParent(entityEngineXmlTag().inside(entityEngineXmlFile())))

    public static final PsiElementPattern ENTITY_OR_VIEW_CALL_COMPL = psiElement().inside(ENTITY_OR_VIEW_CALL)
    public static final PsiElementPattern SERVICE_DEF_CALL_COMPL = psiElement().inside(SERVICE_DEF_CALL)
    public static final PsiElementPattern ENTITY_FIELD_COMPL = psiElement().inside(ENTITY_FIELD_CALL)
    public static final PsiElementPattern ENTITY_TAG_CALL_COMPL = psiElement().inside(ENTITY_TAG_CALL)
    public static final PsiElementPattern ENTITY_FIELD_IN_DATALOAD_COMPL =
            psiElement().inside(ENTITY_FIELD_IN_DATALOAD)

    public static final XmlAttributeValuePattern FORM_NAME_IN_DEFINITION = xmlAttributeValue().andOr(
            xmlAttributeValue()
                    .withParent(xmlAttribute(NAME).withParent(xmlTag().withName(FORM))),
            xmlAttributeValue()
                    .withParent(xmlAttribute(NAME).withParent(xmlTag().withName("${FORM_NS_PREFIX}form")
                            .withNamespace(FORM_NS_URL))),
    )

    public static final XmlAttributeValuePattern MENU_NAME_IN_DEFINITION = xmlAttributeValue().andOr(
            xmlAttributeValue()
                    .withParent(xmlAttribute(NAME).withParent(xmlTag().withName('menu'))),
            xmlAttributeValue()
                    .withParent(xmlAttribute(NAME).withParent(xmlTag().withName("${MENU_NS_PREFIX}menu")
                            .withNamespace(MENU_NS_URL))),
    )

    public static final XmlAttributeValuePattern SCREEN_NAME_IN_DEFINITION = xmlAttributeValue().andOr(
            xmlAttributeValue()
                    .withParent(xmlAttribute(NAME).withParent(xmlTag().withName(SCREEN))),
            xmlAttributeValue()
                    .withParent(xmlAttribute(NAME).withParent(xmlTag().withName("${SCREEN_NS_PREFIX}screen")
                            .withNamespace(SCREEN_NS_URL))),
    )
    public static final XmlAttributeValuePattern URI_IN_REQUEST_DEFINITION = xmlAttributeValue()
            .withParent(xmlAttribute('uri').withParent(xmlTag().withName('request-map')))

    public static final XmlAttributeValuePattern ENTITY_ALIAS_IN_ALIAS_ALL = xmlAttributeValue()
            .withParent(xmlAttribute(ENT_ALIAS).withParent(xmlTag().withName('alias-all')))

    public static final XmlAttributeValuePattern ENTITY_ALIAS_IN_ALIAS = xmlAttributeValue()
            .withParent(xmlAttribute(ENT_ALIAS).withParent(xmlTag().withName(ALIAS)))

    public static final XmlAttributeValuePattern ENTITY_ALIAS_IN_VIEW_LINK = xmlAttributeValue()
            .withParent(xmlAttribute(ENT_ALIAS).withParent(xmlTag().withName(V_LINK)))

    public static final XmlAttributeValuePattern REL_ENTITY_ALIAS_IN_VIEW_LINK = xmlAttributeValue()
            .withParent(xmlAttribute('rel-entity-alias').withParent(xmlTag().withName(V_LINK)))

    public static final XmlAttributeValuePattern SECTION_ATTR_IN_SCREEN_WITH_DECORATOR = xmlAttributeValue().andOr(
            xmlAttributeValue().withParent(nameAttr().withParent(decoratorSectionTag())),
            xmlAttributeValue().withParent(nameAttr().withParent(decoratorSectionTagInScreenNs()))
    )

    //============================================
    //       UTILITY METHODS
    //============================================
    static XmlAttributePattern makeAttrPattern(String attrName) {
        return xmlAttribute().withName(attrName)
    }

    static XmlAttributePattern makeAttrAndValPattern(String attrName, String attrVal) {
        return xmlAttribute().withName(attrName).withValue(string().contains(attrVal))
    }

    static Capture makeTagPattern(String tagName) {
        return xmlTag().withName(tagName)
    }

    static Capture makeTagPatternWithNotCond(String tagName, XmlTagPattern notPattern) {
        return xmlTag().withName(tagName).andNot(notPattern)
    }

    static XmlFilePattern.Capture entityEngineXmlFile() { return xmlFile().withRootTag(entityEngineXmlTag()) }

    static XmlAttributePattern pageAttr() { return makeAttrPattern(PAGE) }

    static XmlAttributePattern navigationMenuNameAttr() { return makeAttrPattern('navigation-menu-name') }

    static XmlAttributePattern extendsAttr() { return makeAttrPattern('extends') }

    static XmlAttributePattern valueAttr() { return makeAttrPattern(VALUE) }

    static XmlAttributePattern targetAttr() { return makeAttrPattern('target') }

    static XmlAttributePattern targetFormNameAttr() { return makeAttrPattern('target-form-name') }

    static XmlAttributePattern nameAttr() { return makeAttrPattern(NAME) }

    static XmlAttributePattern invokeAttr() { return makeAttrPattern(INVOKE) }

    static XmlAttributePattern fieldAttr() { return xmlAttribute('field') }

    static XmlAttributePattern fieldNameAttr() { return xmlAttribute('field-name') }

    static XmlAttributePattern relFieldNameAttr() { return xmlAttribute('rel-field-name') }

    static XmlAttributePattern serviceLikeAttr() {
        return xmlAttribute().withName(SERVICE, 'service-name', 'serviceName')
    }

    static XmlAttributePattern groovyEngineAttrValue() { return makeAttrAndValPattern(ENGINE, 'groovy') }

    static XmlAttributePattern groupEngineAttrValue() { return makeAttrAndValPattern(ENGINE, GROUP) }

    static XmlAttributePattern javaEngineAttrValue() { return makeAttrAndValPattern(ENGINE, JAVA) }

    static XmlAttributePattern typeScreenAttrValue() { return makeAttrAndValPattern(TYPE, SCREEN) }

    static XmlAttributePattern javaTypeAttrValue() { return makeAttrAndValPattern(TYPE, JAVA) }

    static XmlAttributePattern serviceTypeAttrValue() { return makeAttrAndValPattern(TYPE, SERVICE) }

    static Capture decoratorScreenTag() {
        return makeTagPatternWithNotCond('decorator-screen',
                xmlTag().withChild(xmlAttribute(LOCATION).withValue(string().contains(DYNAMIC_START))))
    }

    static Capture viewMapTag() { return makeTagPattern('view-map') }

    static Capture includeScreenTag() { return makeTagPattern('include-screen') }

    static Capture entityEngineXmlTag() { return xmlTag().withName('entity-engine-xml') }

    static Capture includeMenuTag() { return makeTagPattern('include-menu').andNot(withDynamicLocation()) }

    static Capture eventTag() { return makeTagPattern('event') }

    static Capture linkTag() { return makeTagPattern('link') }

    static Capture linkTagInFormNs() { return makeTagPattern("${FORM_NS_PREFIX}link").withNamespace(FORM_NS_URL) }

    static Capture linkTagInScreenNs() { return makeTagPattern("${SCREEN_NS_PREFIX}link").withNamespace(SCREEN_NS_URL) }

    static Capture linkTagInMenuNs() { return makeTagPattern("${MENU_NS_PREFIX}link").withNamespace(MENU_NS_URL) }

    static Capture hyperlinkTag() { return makeTagPattern('hyperlink') }

    static Capture hyperlinkTagInFormNs() {
        return makeTagPattern("${FORM_NS_PREFIX}hyperlink").withNamespace(FORM_NS_URL)
    }

    static Capture screenletTag() { return makeTagPattern('screenlet') }

    static Capture keyMapTag() { return xmlTag().withName('key-map') }

    static Capture viewLinkTag() { return xmlTag().withName(V_LINK) }

    static Capture gridTag() { return makeTagPattern('grid') }

    static Capture includeGridTag() { return makeTagPattern('include-grid') }

    static Capture includeFormTag() { return makeTagPattern('include-form') }

    static Capture formTag() { return makeTagPattern(FORM) }

    static Capture lookupTag() { return makeTagPattern('lookup') }

    static Capture lookupTagInFormNs() {
        return makeTagPattern("${FORM_NS_PREFIX}lookup").withNamespace(FORM_NS_URL)
    }

    static Capture responseTag() { return makeTagPattern('response') }

    static Capture serviceTag() { return makeTagPattern(SERVICE) }

    static Capture groupTag() { return makeTagPattern(GROUP) }

    static Capture invokeTag() { return makeTagPattern(INVOKE) }

    static Capture aliasTag() { return xmlTag().withName(ALIAS) }

    static Capture eventTagInSiteConfNs() {
        return xmlTag().withName("${SITE_CONF_NS_PREFIX}event").withNamespace(SITE_CONF_NS_URL)
    }

    static Capture decoratorScreenTagInScreenNs() {
        return xmlTag().withName("${SCREEN_NS_PREFIX}decorator-screen").withNamespace(SCREEN_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture withDynamicLocation() {
        return xmlTag().withChild(xmlAttribute(LOCATION).withValue(string().contains(DYNAMIC_START)))
    }

    static Capture includeScreenInFormNs() {
        return xmlTag().withName("${FORM_NS_PREFIX}include-screen").withNamespace(FORM_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture gridTagInScreenNs() {
        return xmlTag().withName("${SCREEN_NS_PREFIX}include-grid").withNamespace(SCREEN_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture gridTagInFormNs() {
        return xmlTag().withName("${FORM_NS_PREFIX}include-grid").withNamespace(FORM_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture includeScreenInScreenNs() {
        return xmlTag().withName("${SCREEN_NS_PREFIX}include-screen").withNamespace(SCREEN_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture includeMenuInFormNs() {
        return xmlTag().withName("${FORM_NS_PREFIX}include-menu").withNamespace(FORM_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture includeMenuInScreenNs() {
        return xmlTag().withName("${SCREEN_NS_PREFIX}include-menu").withNamespace(SCREEN_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture viewMapInSiteConfNs() {
        return xmlTag().withName("${SITE_CONF_NS_PREFIX}view-map").withNamespace(SITE_CONF_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture formTagInScreenNs() {
        return xmlTag().withName("${SCREEN_NS_PREFIX}include-form").withNamespace(SCREEN_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture includeFormTagInFormNs() {
        return xmlTag().withName("${FORM_NS_PREFIX}include-form").withNamespace(FORM_NS_URL)
                .andNot(withDynamicLocation())
    }

    static Capture formTagWithFormNs() {
        return xmlTag().withName("${FORM_NS_PREFIX}form").withNamespace(FORM_NS_URL).andNot(withDynamicLocation())
    }

    static Capture responseTagInSiteConfNs() {
        return xmlTag().withName("${SITE_CONF_NS_PREFIX}response").withNamespace(SITE_CONF_NS_URL)
                .andNot(withDynamicLocation())
    }

    static XmlAttributeValuePattern dynamicElement() {
        return xmlAttributeValue().withValue(string().contains(DYNAMIC_START))
    }

    static Capture decoratorSectionTag() {
        return xmlTag().withName('decorator-section')
    }

    static Capture decoratorSectionTagInScreenNs() {
        return xmlTag().withName("${SCREEN_NS_PREFIX}decorator-section").withNamespace(SCREEN_NS_URL)
                .andNot(withDynamicLocation())
    }

}
