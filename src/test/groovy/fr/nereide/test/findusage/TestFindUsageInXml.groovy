package fr.nereide.test.findusage

import com.intellij.psi.PsiElement
import com.intellij.usages.Usage
import fr.nereide.test.BaseOfbizPluginTestCase

class TestFindUsageInXml extends BaseOfbizPluginTestCase {


    static final String BASE_TEST_DIR = 'src/test/resources/testData/findusage'

    protected String getDestination() { return null }

    protected String getFileType() { return 'xml' }

    @Override
    protected void setUp() {
        super.setUp()
        myFixture.copyDirectoryToProject('assets', '')
    }

    @Override
    protected String getTestDataPath() {
        return "src/test/resources/testData/findusage"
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
        Collection<Usage> usages = myFixture.testFindUsagesUsingAction(file)
        assert 'Wrong number of usages found', usages.size() == 3
    }
}
