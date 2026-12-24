package prodhist;

import org.junit.jupiter.api.Test;
import prodhist.entities.MetaFile;
import prodhist.entities.MetaFileProps;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static prodhist.MetaFileUtils.parseMetaFile;
import static prodhist.MetaFileUtils.serializeMetaFile;
import static prodhist.PatternTools.isPatternMatched;

class ProdHistTest {

    @Test
    void test() {
        String correctName   = "X_PROD_VDSM_20191201_135219.1p1.meta.json";
        String incorrectName = "X_PROD_VDSM_20191201p135219.1p1.csv.gz";
        assertTrue(isPatternMatched(correctName));
        assertFalse(isPatternMatched(incorrectName));
    }

    @Test
    void testfromDataFileToMetaFileName() {
        assertEquals("RK_PROD_RMPL_20191121_140120.meta.json",
                PatternTools.fromDataFileToMetaFileName("RK_PROD_RMPL_20191121p140120.1p1.csv.gz"));
    }

    static MetaFile etalon() {
        MetaFile metaFile = new MetaFile();
        metaFile.version = "1.0.0";
        metaFile.table_name = "PROD";
        metaFile.props = new ArrayList<>();
        metaFile.props.add(new MetaFileProps("X_PROD_VDSM_20191121_140120.1p1.csv.gz", 220, "23409857289"));
        metaFile.props.add(new MetaFileProps("X_PROD_VDSM_20191121_140120.1p2.csv.gz", 330, "54639576987"));
        return metaFile;
    }

    static MetaFile damaged_etalon() {
        MetaFile metaFile = new MetaFile();
        metaFile.version = "1.0.0";
        metaFile.table_name = "PROD";
        metaFile.props = new ArrayList<>();
        metaFile.props.add(new MetaFileProps("file1.csv.gz", 1, "xxxxxxxxxxxxxxxxxx"));
        metaFile.props.add(new MetaFileProps("file2.csv.gz", 2, "yyyyyyyyyyyyyyyyyy"));
        return metaFile;
    }

    static String demoJson = """
                {
                  "version": "1.0.0",
                  "table_name": "PROD",
                  "files": [
                    {
                      "file_name": "X_PROD_VDSM_20191121_140120.1p1.csv.gz",
                      "line_count": 220,
                      "md5sum": "23409857289"
                    },
                    {
                      "file_name": "X_PROD_VDSM_20191121_140120.1p2.csv.gz",
                      "line_count": 330,
                      "md5sum": "54639576987"
                    }
                  ]
                }""";

    @Test
    void prefixTest() {
        assertTrue(PatternTools.startsWithDailyDimProdVer("etl/PROD/VDSM_20191201_135219.1p1.csv.gz"));
        assertTrue(PatternTools.startsWithDailyDimProdVer("etl/PROD_V2/VDSM_20191201_135219.1p1.csv.gz"));
        assertFalse(PatternTools.startsWithDailyDimProdVer("etl/PROX"));
    }

    @Test
    void parseMetaFileJson() {
        MetaFile metaFile = parseMetaFile(demoJson);
        assertTrue(metaFile.props.size() == 2);
        assertTrue(metaFile.props.get(0).file_name.equals("X_PROD_VDSM_20191121_140120.1p1.csv.gz"));
        assertTrue(metaFile.props.get(0).md5sum.equals("23409857289"));
        assertTrue(metaFile.props.get(0).line_count == 220);
    }

    @Test
    void testSerializeMetaFileIntoJson() {
        MetaFile etalonMetaFile = etalon();
        assertEquals(demoJson, serializeMetaFile(etalonMetaFile));
    }

    @Test
    void testLongestCommonPrefix() {
        String[] strings = {"flower","flow","flight"};
        assertEquals("fl", PatternTools.longestCommonPrefix(strings));
    }

    @Test
    void testMetaFileUtils() {
        // Given:
        MetaFile v0 = damaged_etalon();
        // When:
        MetaFile v1 = MetaFileUtils.replaceFileName(v0, "file1.csv.gz", "corp_file1.csv.gz");
        MetaFile v2 = MetaFileUtils.replaceFileName(v1, "file2.csv.gz", "corp_file2.csv.gz");
        MetaFile v3 = MetaFileUtils.replaceFileName(v2, "zzz", "ooo");
        // Then:
        assertEquals(2, v3.props.size());

            MetaFileProps props1 = v3.props.get(0);
            assertEquals("corp_file1.csv.gz", props1.file_name);
            assertEquals(1, props1.line_count);
            assertEquals("xxxxxxxxxxxxxxxxxx", props1.md5sum);

            MetaFileProps props2 = v3.props.get(1);
            assertEquals("corp_file2.csv.gz", props2.file_name);
            assertEquals(2, props2.line_count);
            assertEquals("yyyyyyyyyyyyyyyyyy", props2.md5sum);

    }

}
