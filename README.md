# בדיקות אוטומטיות ל-Tili

פרויקט בדיקות לאתר [tiliapp.co.il](https://tiliapp.co.il), עם Java, Selenium, TestNG ו-Maven. הבדיקות מבוססות על תסריטי הבדיקה הידניים של האתר, ולכל בדיקה מצורף מספר התסריט שלה.

## הרצה

דרושים Java 21 ומעלה, Maven ו-Chrome.

```bash
mvn test
```

| מה מריצים | פקודה |
|---|---|
| רגרסיה מול האתר החי (ברירת מחדל) | `mvn test` |
| תקלות ידועות | `mvn test -Dgroups=known-bugs` |
| בדיקות API | `mvn test -Dgroups=api` |
| מסך ניהול, בדמו מקומי בלבד | `mvn test -Dgroups=demo -DbaseUrl=http://localhost:5175` |
| תקלות ידועות בדמו | `mvn test -Dgroups=demo-bugs -DbaseUrl=http://localhost:5175` |

- בלי לפתוח חלון דפדפן: `-Dheadless=true`
- דפדפן אחר: `-Dbrowser=firefox` או `-Dbrowser=safari`. בדיקות שדורשות יכולות של Chrome ידולגו
- בדיקות ה-API דורשות את משתני הסביבה `TILI_API_URL` ו-`TILI_API_KEY`
- דוח HTML אחרי הרצה: `mvn surefire-report:report-only`, ונשמר ב-`target/reports/surefire.html`
- צילומי מסך של כישלונות נשמרים ב-`target/screenshots`

## תקלות ידועות

הבדיקות בקבוצות `known-bugs` ו-`demo-bugs` מתארות את ההתנהגות הנכונה, ולכן **הן נכשלות כל עוד התקלה פתוחה**. אחרי תיקון הבדיקה עוברת, ואז מעבירים אותה לקבוצה `regression`.

## מבנה

- `src/main/.../pages`: מחלקה לכל עמוד או חלון, עם הרכיבים והפעולות שלו (Page Object)
- `src/test/.../tests`: הבדיקות, לפי תחום. `BaseTest` פותח דפדפן נקי לכל בדיקה

## כיסוי

| תחום | תסריטים | מחלקה |
|---|---|---|
| חיפוש וסינון | TC-001 עד TC-013, TC-057 | `SearchTest` |
| פרטי מקום, קופונים ושמורים | TC-014 עד TC-016, TC-024 עד TC-026, TC-060 | `PlaceTest` |
| התחברות וטולי | TC-021 עד TC-023, TC-040 | `AccountTest` |
| טפסים | TC-027 עד TC-029, TC-031 עד TC-033, TC-049 | `FormsTest` |
| מסך ניהול | TC-034 עד TC-038, TC-053, TC-058 | `AdminTest` |
| נגישות | TC-043 עד TC-045, TC-059 | `AccessibilityTest` |
| ניווט ותצוגה | TC-046, TC-048, TC-054 עד TC-056, טעינת הגופן | `NavigationTest` |
| API | TC-050 עד TC-052 | `ApiTest` |

**נשארו ידניים:** TC-017 עד TC-020, TC-039, TC-041 ו-TC-042 דורשים חשבון Google אמיתי. TC-030 שולח פנייה אמיתית ודורש בדיקה של תיבת המייל. TC-047 הוא הרצה בכמה דפדפנים ובמכשיר נייד. TC-061 תלוי בגופן שמותקן במחשב, ולכן נבדק ידנית.
