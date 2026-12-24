package prodhist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import prodhist.entities.MetaFile;
import prodhist.entities.MetaFileProps;

public class MetaFileUtils {

    static Logger logger = LoggerFactory.getLogger("meta-file-utils");

    public static MetaFile replaceFileName(MetaFile oldMetaFile, String oldFileName, String newFileName) {
        MetaFile newMetaFile = new MetaFile(oldMetaFile);
        for(MetaFileProps oldProps : oldMetaFile.props) {
            if (oldProps.file_name.equals(oldFileName)) {
                newMetaFile.props.add(
                        new MetaFileProps(
                                newFileName,
                                oldProps.line_count,
                                oldProps.md5sum
                        ));
            } else {
                newMetaFile.props.add(
                        new MetaFileProps(
                                oldProps.file_name,
                                oldProps.line_count,
                                oldProps.md5sum
                        ));
            }

        }
        return newMetaFile;
    }

    public static MetaFile parseMetaFile(String json) {
        return new Gson().fromJson(json, MetaFile.class);
    }

    public static String serializeMetaFile(MetaFile metaFile) {
        return new GsonBuilder().setPrettyPrinting().create().toJson(metaFile);
    }

}
