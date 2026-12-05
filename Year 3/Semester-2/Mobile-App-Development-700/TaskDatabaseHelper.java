public class TaskDatabaseHelper extends SQLiteOpenHelper {

    // EXPLANATION (TASK 1): Declared constants for database and table names to avoid typos and hardcoding strings throughout the class.
    private static final String DATABASE_NAME = "taskdb";
    private static final String TABLE_NAME = "taskstb";

    public TaskDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // EXPLANATION (TASK 2): Constructed a SQL CREATE TABLE string defining the four columns and their data types, then executed it.
        String sql = "CREATE TABLE " + TABLE_NAME + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "taskname TEXT NOT NULL, "
                + "priority TEXT NOT NULL, "
                + "duedate TEXT NOT NULL);";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        // EXPLANATION (TASK 3): Drops the existing table and calls onCreate again. This handles database version updates smoothly.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // EXPLANATION (TASK 4): Built the insert method using ContentValues to pair data with columns safely. Returns a boolean confirming if the insert was successful (i.e., row ID is not -1).
    public boolean insertTask(String taskName, String priority, String dueDate) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("taskname", taskName);
        cv.put("priority", priority);
        cv.put("duedate", dueDate);

        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result != -1;
    }
}