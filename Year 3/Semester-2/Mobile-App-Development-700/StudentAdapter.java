import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private ArrayList<Student> studentList;

    public StudentAdapter(ArrayList<Student> studentList) {
        this.studentList = studentList;
    }

    // 1. Inflates the row XML and wraps it in a ViewHolder
    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    // 2. Binds data from the list at 'position' into the ViewHolder's views
    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student current = studentList.get(position);
        holder.tvName.setText(current.getName());
        holder.tvCourse.setText(current.getCourse());
    }

    // 3. Tells the RecyclerView how many total items exist
    @Override
    public int getItemCount() {
        return studentList.size();
    }

    // 4. Inner ViewHolder class caching row view references
    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCourse;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvCourse = itemView.findViewById(R.id.tvCourse);
        }
    }
}