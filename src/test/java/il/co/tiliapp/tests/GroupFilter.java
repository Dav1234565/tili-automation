package il.co.tiliapp.tests;

import java.util.List;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

/**
 * Maven selects tests by group, but an IDE runs the whole class.
 * A mixed run is therefore reduced to regression tests. Any single test can still be run directly.
 */
public class GroupFilter implements IMethodInterceptor {
    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
        if (System.getProperty("groups") != null) {
            return methods;
        }
        List<IMethodInstance> selected = methods.stream().filter(m -> isIn(m, BaseTest.REGRESSION)).toList();
        if (selected.isEmpty()) {
            selected = methods.stream().filter(this::canRunHere).toList();
        }
        if (selected.size() < methods.size()) {
            List<IMethodInstance> running = selected;
            System.out.println("Not run (not regression, or environment not configured): " + methods.stream()
                .filter(m -> !running.contains(m))
                .map(m -> m.getMethod().getMethodName() + " " + List.of(m.getMethod().getGroups()))
                .distinct().toList());
        }
        return selected;
    }

    /** Demo tests need a local instance; API tests need environment variables. */
    private boolean canRunHere(IMethodInstance method) {
        if (isIn(method, BaseTest.DEMO) || isIn(method, BaseTest.DEMO_BUGS)) {
            return System.getProperty("baseUrl", "").startsWith("http://localhost");
        }
        return !isIn(method, "api") || System.getenv("TILI_API_KEY") != null;
    }

    private static boolean isIn(IMethodInstance method, String group) {
        return List.of(method.getMethod().getGroups()).contains(group);
    }
}
