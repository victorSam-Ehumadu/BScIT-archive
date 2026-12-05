public class MainActivity2 extends AppCompatActivity {

    EditText editTaskName, editPriority, editDueDate;
    Button btnAdd, btnDelete;
    TaskDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new TaskDatabaseHelper(this);

        // EXPLANATION (a): Found and initialized all five views so they can be referenced in the click listeners.
        editTaskName = findViewById(R.id.editTaskName);
        editPriority = findViewById(R.id.editPriority);
        editDueDate = findViewById(R.id.editDueDate);
        btnAdd = findViewById(R.id.btnAdd);
        btnDelete = findViewById(R.id.btnDelete);

        // EXPLANATION (b): Added a click listener to extract the string values, pass them to the insertTask method, and dynamically generate a success/failure Toast based on the returned boolean.
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editTaskName.getText().toString().trim();
                String priority = editPriority.getText().toString().trim();
                String dueDate = editDueDate.getText().toString().trim();

                boolean success = dbHelper.insertTask(name, priority, dueDate);

                Toast.makeText(MainActivity.this,
                        success ? "Task added" : "Failed to add task",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // EXPLANATION (c): Added a click listener to grab the text, open a writable database instance, and run the delete method. It uses a parameterized array `new String[]{name}` rather than concatenating the SQL string to protect against SQL injection.
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editTaskName.getText().toString().trim();
                SQLiteDatabase db = dbHelper.getWritableDatabase();

                int rows = db.delete("taskstb", "taskname=?", new String[]{name});
                db.close();

                Toast.makeText(MainActivity.this,
                        rows > 0 ? "Task deleted" : "No matching task found",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}