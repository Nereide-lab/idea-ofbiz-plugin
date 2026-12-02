# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/)
and this project adheres to [Semantic Versioning](http://semver.org/).

## [Unreleased]
### Added
- [#6] Find usages on entities, views and services: ctrl+click on the name shows every usage, in xml, java and groovy
### Changed
- [#NA] Updated IntelliJ Platform to 2026.3 and the IntelliJ Platform Gradle Plugin to 2.20.1
- [#NA] Project is now built with Java 25, minimum supported IDE build is now 262
- [#NA] Updated Gradle to 9.9.2

## [1.7.16]
### Added
- [#44] adds an inspection for calls to cache on query count.
### Changed
- [#44] Small refactos
- [#46] Changed the references for Entity, views and services that now resolves to the element name, not the full tag
- [#NA] Updated various libs(Codenarc and Groovy for the biggest ones ), intellij version, update gradle from version 8 to 9.

## [1.7.15]
### Changed
- [#NA] Update intellij dependency version and compatible intellij IDE versions

## [1.7.14]
### Fixed
- [#43] disables groovy service out completions, because they break other things

## [1.7.13]
### Fixed
- [#NA] disables groovy service out completions, because they break other things

## [1.7.12]
### Added
- [#41] Added completion in groovy on a map used on a service call.
### Changed
- [#41] updated intellij build version from '2025.3' to '2025.3.3'

## [1.7.11]
### Changed
- [#NA] Updated intellij platform plugin from 2.7 to 2.11
- [#NA] Updated changelog plugin version from 2.2.1 to 2.5.0
- [#NA] Updated intellij version from 2025.2 to 2025.3
- [#NA] Updated gradle version from 8.8 to 8.14
- [#NA] Other small updates

## [1.7.10]
### Added
- [#38] Adds the inspection for controller requests without security
- [#39] Adds a new pattern for file references in theme files

## [1.7.9]
### Changed
- [#NA] Updated min version to `261`, and updated `commons-text` to 1.15.

## [1.7.8]
### Added
- [#34] Added a pattern for references to request map in lookups.
- [#37] Applied Codenarc rules to test sources
- [#36] Improves the UiLabelReference system to enable references in multi labels attributes
  - Improves the inspection accordingly

## [1.7.7]
### Changed
- [#31] Applied codenarc to

## [1.7.6]
### Changed
- [#NA] Made compatible with 25.3

## [1.7.5]
### Fixed
- [#29] Fixed some cases of false duplicate uri inspection, by taking the method (http) into account.
  - Cases are mostly remaining, but requires a full webapp and request maps look and mapping to be acurate. Maybe later..
- [#35] Fixed a flawed inspection
  - The cache on never cache entity inspection was looking in views recursively, which was a mistake

## [1.7.4]
### Fixed
- [#27] Added fields added in extends entity to completion results when doing completion of entity fields.
### Added
- [#28] Gutter icon for extended entities in Java, groovy and Xml.
- [#NA] Increased max intellij version to 25.2

## [1.7.3]
### Added
- [#24] Reference to service engines (with relevant dom interfaced)
- [#25] Added completion for Screen sections in screen with decorators (with relevant dom interfaced)

### Fixed
- Fixed a potential NPE when collecting Uris in components

### Changed
- [#26] Small refactor of DomManager call

## [1.7.2]
### Changed
- [#23] Updated and cleaned-up build.gradle file
### Added
- [#20] Added gutter flag for entities with an ECA.
  - If entity only has one eca, clicking will navigate to the ECA.
  - If multiple ECA exists, a clic will display the list.
- [#21] Added gutter flag for services with an ECA.
  - If service only has one eca, clicking will navigate to the ECA.
  - If multiple ECA exists, a clic will display the list.

## [1.7.1]
### Added
- [#18] Adds the service not found inspection for java, xml, and groovy
- [#19] Adds the entity not found inspection for java, xml, and groovy
- [#19] Adds the missing descriptions to inspections (very light descriptions)

## [1.7.0] Technical update, Activator, and refacto
### Changed
- [#NA] Updated Intellij version to 2025.1
- [#NA] Updated java and gradle versions
- [#NA] Updated several dependencies
- [#17] Transforms the ProjectServiceInterface to an annotated LightService class
- [#NA] Adds an Activator service to mimic the way Eclipse activates plugins.
  - Instead of an Activator (Like in Eclipse), uses a light service that checks the source package in the project.
  - All processes added by the plugin return null instead of doing the search work.
  - A bit hacky, but Intellij framework doesn't provide an Activator-like interface.

### Added
- [#15] Added completion for aliases in xml files

## [1.6.5]
### Added
- [#8] Added small groovy template. Dynamic templating like in my mind is too much ambition for now
- [#12] Added duplicate inspections for Screens, Forms, Menus, Request uris, Services, View-entities and entities, 
### Fixed
- [#13] Fixed a Npe occurring when hovering cursor on non existing object

## [1.6.4]
### Fixed
- [#11] made UiLabelReference soft to avoid error detections
### Changed
- set max version to 25.1 build
- Big inspection test rewrite
- [#11] Created the inspection for labels not found with creation quickfix

## [1.6.3] Various rewrites
### Changed
- Small type change in Project service impl
- removes a todo in patterns (no other option at this point)
- Various optimisations, groovy syntax changes, and codes candy
- Big DOM files cleanup

## [1.6.2]
### Added
- [#NA] Added missing patterns for entity name with delegator class in groovy and XML
- [#10] Adds service name navigation and completion on serviceName attribute

### Changed
- moved inspections declaration in dedicated file
- Updated to intellij 243

## [1.6.1]
### Added
- [#7] Added the patterns in groovy and java to allow entity references with getRelatedMethod
- [#7] Adds the relevant EntityRelation thingies
- [#NA] Adds the included URIS to uri completion
- [#NA] Massive ProjectService refacto with built-in DomManager and DomService.

### Changed
- Updated the reference tests to get rid of the `strict` parameter.
- Updated to be 2024.2 compliant

### Fixed
- Reactivated the xml groovy injection tests
- Checks a todo in screen references in view maps

## [1.6.0] The completion update: Completion EVERYWHERE
### Added
- [#4] Added Completion in xml for Forms names
- [#4] Added Completion in xml for Screen names
- [#4] Added Completion in xml for Menus names
- [#4] Added Completion in xml for target uris
- Created a dedicated file for completion contributors

### Changed
- Made some changes in the Project structure interface object for more readability
- Switched back to separated Reference objects for screen, menus, and forms to increase readability

### Fixed
- Fixed a small typo with folder references in component based references

## [1.5.9]
### Fixed
- [#2] Fixes references in xml labels in case there is not only a label in the attribute value.

## [1.5.8]
### Changed
- [#3] Returns a multi reference for services in case of multiple implementations for a single service name.

## [1.5.7]
### Added
- Adds 'path' attribute to checked files locations
- Adds form not found inspection with quickfix
- Adds screen not found inspection
### Fixed
- Removes the dynamic elements or elements with dynamic location from patterns

## [1.5.6]
### Added
- Added an option to create a file on file not found detection
- Rollback switching to latest-eap for tests (unstable groovy handling)

## [1.5.5]
### Fixed
- Fixed an NPE in InspectionUtil in non OFBIZ projects

## [1.5.4]

### Added
- Updated Intellij gradle plugin from 15 to 16
- Added inspection on cache call on a never-cache entity

## [1.5.3]

### Added
- Updated Tests to run on latest EAP version
- Updated groovy version to Groovy 4
- Updated to Intellij version 23.3

## [1.5.2]

### Added
- Updated to Intellij version 23.2
- Updated Intellij gradle plugin

## [1.5.1]

### Fixed
- Fixed the recuperation of component dirs that brought back test directories and broke some references

### Added
- Added code inspection in xml for strings in location attribute that checks if there is indeed a file at the end of the path.

## [1.5.0] Entity fields completion update

### Added
- Added entity fields completion in Java, Groovy, and Xml

## [1.4.8]

### Fixed
- Fixed security issues mentioned in https://youtrack.jetbrains.com/issue/IDEA-317841/Upgrading-plugin-from-2022.3-to-2023.1-breaks-language-injection-tests

### Changed
- Updated to 223.1 version
- Commented Groovy injection tests until they are repaired

## [1.4.7]

### Added
- Added a specific pattern for grids instead of using the form one
- Added a control for references singleness in tests

### Fixed
- Fixed a bug when getting reference for a form un compounds

### Changed
- Splitting patterns in extension specific files
- Again, massive refactoring of patterns
- Use of the doTest() syntax in compound tests

## [1.4.6]

### Changed
- Updated Intellij gradle plugin from 1.10 to 1.12
- Upgraded gradle version from 7.2 to 7.3

### Added
- Added reference to datasources in delegator definition
- Added OFBiz specific Groovy injections in xml files

## [1.4.5] The refactor update

### Added
- Added reference from xml service definition with group engine to service definition that are called.

### Changed
- Massive simplification of entity reference
- Massive simplification of service reference
- Some test refactor

### Fixed
- Added fixes for two NPE errors when getting files or script
- Fixed condition syntax and removed some non-idiomatic try / catch
- Fixed reference from makeValue() method towards an entity definition in groovy

## [1.4.4]

### Changed
- Changed Groovy version from 3.0.9 to 3.0.13
- Changed Intellig gradle plugin 1.10.0 to 1.10.1
- Tests now run on 22.3 version
- Updated gradle from 7.1 to 7.2

### Fixed
- Fixed java target and source version
- Fixed broken plugin for 2022.3

## [1.4.3]

### Added
- Added 2022.3 support
- Update intellij gradle plugin to 1.10

## [1.4.2]

### Added
- Added reference from xml service definition to groovy methode in script file

### Changed
- Refactor of Java and groovy references

## [1.4.1]

### Added
- Added 3 missing patterns for refs inside a form field

## [1.4.0]

### Added
- Added references and ability to ctrl-click in compound files
- Added compound dom description
- Added tests for most references

### Changed
- Massive refactor of patterns
- Some general cleanup

## [1.3.1]

### Added
- Added some tests for xml references

### Fixed
- Fixed a small typo in CHANGELOG

## [1.3.0]

### Added
- Added beta version of hover documentation for following elements :
  - Services
  - Entities and views
  - Labels
- Added tests for most of previous items

## [1.2.2]

### Added
- Added support for Intellij 2022.2
- Upgraded intellij gradle plugin to 1.9

## [1.2.1]

### Fixed
- Fixed NPE error in groovy completion when Inferred type is not found

## [1.2.0]

### Added
- Added completion for a Generic Value to a certain extent (still heavily beta)
- Added some tests, still a lot of tests to add
- Added reference in groovy towards services in run instruction
  - Ex : `run service: "createProductPromo"`

### Changed
- Updated test architecture
- Updated Intellij and groovy dependencies

### Fixed
- Fixed a broken reference to View Entities in groovy

## [1.1.1]

### Added
- Added compatibility with Intellij 2022

### Changed
- Updated intellij Gradle plugin version
- Updated Groovy lib Version
- Updated Junit version

### Fixed

## [1.1.0]

### Added
- Added (pretty) completion for service and entity name in groovy, java, and xml files
- Added tests for completion
- Added some tests for entity reference and screen reference (not extensive though)
- Added a plugin main logo
- Added some custom icons for some files as a test, more to come later.

### Changed

### Fixed
- Wrong screen reference returned in case of two screens that wear the same name in different components inside a controller file
- Fixed a bug that couldn't find a file when the path contained the component name

## [1.0.1] 2021-10-20

### Added
- Added support fort Intellij version 2021-3

### Changed

### Fixed

## [1.0.0] - 2021-10-20

### Added
- references from xml towards entity, view-entity, and services definitions, as well as labels, screens, forms and menus.
- references from java towards entity, view-entity, and services definitions as well as labels.
- [WIP] references from groovy towards entity, view-entity, and services definitions.

### Changed

### Fixed
