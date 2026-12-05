public class MainActivity extends AppCompatActivity {

    Button btnHome, btnProfile, btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // EXPLANATION (TASK 1): Initialize the views so they are not null when interacted with.
        btnHome = findViewById(R.id.btnHome);
        btnProfile = findViewById(R.id.btnProfile);
        btnSettings = findViewById(R.id.btnSettings);

        // EXPLANATION (TASK 2): Implement onClick for btnHome.
        // It starts a transaction, replaces the container's current fragment with HomeFragment, and commits the change.
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
            }
        });

        // EXPLANATION (TASK 3): Implement onClick for btnProfile. Uses the identical pattern to swap to ProfileFragment.
        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ProfileFragment())
                    .commit();
            }
        });

        // EXPLANATION (TASK 4): Implement onClick for btnSettings. Uses the identical pattern to swap to SettingsFragment.
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new SettingsFragment())
                    .commit();
            }
        });
    }
}