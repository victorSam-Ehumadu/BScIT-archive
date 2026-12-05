// EXPLANATION (LINE H): Activities must extend AppCompatActivity (or Activity) to inherit Android screen lifecycle functionality.
public class RegistrationActivity extends AppCompatActivity {

    private EditText editUsername, editEmail, editPassword;
    private CheckBox chkTerms;
    private RadioGroup radioAccountType;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // EXPLANATION (LINE I): setContentView links the Java class to the XML layout file.
        setContentView(R.layout.activity_registration); 

        editUsername = findViewById(R.id.editUsername);
        // EXPLANATION (LINE J): findViewById binds the XML view to the Java variable.
        editEmail = findViewById(R.id.editEmail); 
        editPassword = findViewById(R.id.editPassword);
        chkTerms = findViewById(R.id.chkTerms);
        radioAccountType = findViewById(R.id.radioAccountType);
        btnRegister = findViewById(R.id.btnRegister);

        // EXPLANATION (LINE K & L): setOnClickListener triggers the onClick method when the button is tapped.
        btnRegister.setOnClickListener(new View.OnClickListener() { 
            @Override
            public void onClick(View v) { 
                registerUser();
            }
        });
    }

    private void registerUser() {
        String username = editUsername.getText().toString().trim();
        // EXPLANATION (LINE M): getText().toString() extracts the string value currently typed into the EditText.
        String email = editEmail.getText().toString(); 

        // EXPLANATION (LINE N): isEmpty() checks if the string has no characters, used here for validation.
        if (username.isEmpty() || email.isEmpty()) { 
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // EXPLANATION (LINE O): isChecked() returns a boolean indicating if the checkbox is currently ticked.
        if (!chkTerms.isChecked()) { 
            Toast.makeText(this, "You must agree to the terms", Toast.LENGTH_SHORT).show();
            return;
        }

        // EXPLANATION (LINE P): getCheckedRadioButtonId() returns the unique ID of whichever RadioButton is selected inside the group.
        int selectedId = radioAccountType.getCheckedRadioButtonId(); 
        RadioButton selected = findViewById(selectedId);
        String accountType = selected.getText().toString();

        // EXPLANATION (LINE Q): MODE_PRIVATE ensures that the SharedPreferences file can only be accessed by this specific app.
        SharedPreferences prefs = getSharedPreferences("RegPrefs", MODE_PRIVATE); 
        prefs.edit()
            .putString("username", username)
            .putString("accounttype", accountType)
            // EXPLANATION (LINE R): apply() saves the changes to SharedPreferences asynchronously in the background.
            .apply(); 

        Toast.makeText(this, "Registered as " + accountType, Toast.LENGTH_LONG).show();
    }
}