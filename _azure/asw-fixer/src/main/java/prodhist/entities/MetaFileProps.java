package prodhist.entities;

public class MetaFileProps {

    public String file_name;
    public int line_count;
    public String md5sum;

    public MetaFileProps() {

    }

    public MetaFileProps(String file_name, int line_count, String md5sum) {
        this.file_name = file_name;
        this.line_count = line_count;
        this.md5sum = md5sum;
    }

    @Override
    public String toString() {
        return "MetaFileProps{" +
                "file_name='" + file_name + '\'' +
                ", line_count=" + line_count +
                ", md5sum='" + md5sum + '\'' +
                '}';
    }
}
