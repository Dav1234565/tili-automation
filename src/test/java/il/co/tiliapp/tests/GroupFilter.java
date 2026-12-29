package il.co.tiliapp.tests;

import java.util.List;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

/**
 * Maven בוחר אילו בדיקות להריץ לפי קבוצה, אבל סביבת פיתוח כמו VS Code מריצה את כל המחלקה.
 * לכן בהרצה מעורבת נשארות רק בדיקות הרגרסיה. הרצה של בדיקה אחרת לבדה עובדת כרגיל.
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
            System.out.println("לא רצו, כי הן לא בדיקות רגרסיה או שחסרה להן סביבה (ראו README): " + methods.stream()
                .filter(m -> !running.contains(m))
                .map(m -> m.getMethod().getMethodName() + " " + List.of(m.getMethod().getGroups()))
                .distinct().toList());
        }
        return selected;
    }

    /** בדיקות הדמו דורשות הרצה מקומית של האתר, ובדיקות ה-API דורשות משתני סביבה. */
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
