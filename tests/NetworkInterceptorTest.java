import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import okhttp3.Interceptor;
import okhttp3.Request;

public final class NetworkInterceptorTest {
    public static final class Chain implements Interceptor.Chain {
        final Request request;
        int calls;
        boolean fail;
        Chain(String url) { request = new Request(url); }
        public Request request() { return request; }
        public Object proceed(Request r) throws IOException {
            calls++;
            if (r != request) throw new AssertionError("wrong request");
            if (fail) throw new IOException("network error");
            return "original response";
        }
    }
    public static void main(String[] args) throws Exception {
        Class<?> type = Class.forName("io.github.jessire.xiaocanpurify.NetworkAdInterceptor$AdInterceptorInvocationHandler");
        Constructor<?> constructor = type.getDeclaredConstructor(ClassLoader.class);
        constructor.setAccessible(true);
        InvocationHandler handler = (InvocationHandler) constructor.newInstance(NetworkInterceptorTest.class.getClassLoader());
        Interceptor interceptor = (Interceptor) Proxy.newProxyInstance(NetworkInterceptorTest.class.getClassLoader(),
                new Class<?>[]{Interceptor.class}, handler);
        Chain normal = new Chain("https://example.com/orders");
        if (!"original response".equals(interceptor.intercept(normal)) || normal.calls != 1)
            throw new AssertionError("normal traffic must pass through once");
        // No mock Response classes in these fixtures: failure to create a mock must fail open.
        Chain ad = new Chain("https://adprolink.example/ad");
        if (!"original response".equals(interceptor.intercept(ad)) || ad.calls != 1)
            throw new AssertionError("mock failure must pass through once");
        Chain error = new Chain("https://example.com/orders");
        error.fail = true;
        try { interceptor.intercept(error); throw new AssertionError("network failure lost"); }
        catch (IOException expected) {
            if (!"network error".equals(expected.getMessage()) || error.calls != 1)
                throw new AssertionError("original IOException should be unwrapped", expected);
        }
        if (!interceptor.equals(interceptor) || interceptor.equals(new Object()))
            throw new AssertionError("proxy equality");
        System.out.println("PASS: interceptor fail-open and IOException propagation");
    }
}
