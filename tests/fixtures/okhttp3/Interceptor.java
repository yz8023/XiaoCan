package okhttp3;
import java.io.IOException;
public interface Interceptor {
    Object intercept(Chain chain) throws IOException;
    interface Chain {
        Request request();
        Object proceed(Request request) throws IOException;
    }
}
