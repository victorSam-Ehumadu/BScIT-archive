import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private ArrayList<Student> studentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Find the RecyclerView
        recyclerView = findViewById(R.id.recyclerViewStudents);

        // 2. Set the LayoutManager (mandatory - list won't render without it)
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 3. Populate data (e.g., from SQLite) and attach the Adapter
        studentList = new ArrayList<>();
        studentList.add(new Student(1, "Victor", "BSc IT"));
        
        adapter = new StudentAdapter(studentList);
        recyclerView.setAdapter(adapter);
    }
}