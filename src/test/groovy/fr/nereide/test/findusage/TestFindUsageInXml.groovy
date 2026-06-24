package fr.nereide.test.findusage


import com.intellij.usages.UsageInfo2UsageAdapter
import fr.nereide.test.BaseOfbizPluginTestCase

class TestFindUsageInXml extends BaseOfbizPluginTestCase {

    static final String BASE_TEST_DIR = 'src/test/resources/testData/findusage'

    protected static String getFileType() { return 'xml' }

    @Override
    protected void setUp() {
        super.setUp()
        myFixture.copyDirectoryToProject('assets', '')
    }

    @Override
    protected String getTestDataPath() {
        return BASE_TEST_DIR
    }

    private List<String> collectFilesWithUsages(String file) {
        return myFixture.testFindUsagesUsingAction(file).collect { usage ->
            if (usage instanceof UsageInfo2UsageAdapter) {
                return usage.file?.name
            }
            return usage.location?.editor?.file?.name
        }.findAll { it != null }
    }

    /**
     * 1 definition
     * 1 usage in groovy script
     * <code> def myGv = from('EntityTestFindEntityUsage').queryFirst() </code>
     * 1 usage in view
     * <code> <member-entity entity-alias="ETFEU" entity-name="EntityTestFindEntityUsage"/> </code>
     */
    void testFindEntityUsage() {
        String file = "${this.getTestName(false)}.$fileType"
        List<String> fileNames = collectFilesWithUsages(file)

        assert fileNames.any { fileName -> fileName == 'LambServices.groovy' }
        assert fileNames.any { fileName -> fileName == 'LambScript.groovy' }
        assert fileNames.any { fileName -> fileName == 'lamb-entitymodel.xml' }
        assert !(fileNames.any { fileName -> fileName == 'FindEntityUsage.xml' })
    }

}
