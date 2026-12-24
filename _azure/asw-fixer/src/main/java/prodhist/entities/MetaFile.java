package prodhist.entities;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class MetaFile {
    public String version;
    public String table_name;
    @SerializedName("files")
    public List<MetaFileProps> props;

    public MetaFile() {

    }

    public MetaFile(MetaFile metaFile) {
        this.version = metaFile.version;
        this.table_name = metaFile.table_name;
        this.props = new ArrayList<>();
    }

    @Override
    public String toString() {
        return "MetaFile{" +
                "version='" + version + '\'' +
                ", table_name='" + table_name + '\'' +
                ", props=" + props +
                '}';
    }
}
