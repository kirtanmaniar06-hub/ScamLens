package app.scamlens.android.core.sandbox;
oneway interface IResult {
    void complete(long id, int uid, String status, String direction, String amount, String mandate);
}
