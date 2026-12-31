package app.scamlens.android.core.sandbox;
import android.os.ParcelFileDescriptor;
import app.scamlens.android.core.sandbox.IResult;
oneway interface IParser {
    void parse(long id, long deadline, String uri, in ParcelFileDescriptor archive, IResult callback);
}
