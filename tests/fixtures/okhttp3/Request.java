package okhttp3;
public final class Request {
    private final String address;
    public Request(String address) { this.address = address; }
    public Object url() { return address; }
    public String header(String name) { return null; }
}
