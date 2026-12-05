Mobile App Development 700 · Practical Assignment · 402309985

# Smart Pantry Manager — video demonstration script

Four parts in the order Section 5.1 requires, with a running clock. The green track is what you do on screen; the cream track is what you say over it. Read the spoken lines in your own words rather than reciting them — Section 9 requires you to be able to defend any part of it.

Target runtime**6:40**

Hard limits**5:00 – 7:00**

Spoken words**\~960**

Pace**145 wpm**

## Before you hit record

- [ ] **Reset the app to a fresh install** — long-press the app icon → App info → Storage → *Clear storage*. Part 2 opens on the empty-pantry state, which only shows on a clean database.
- [ ] Open the GitHub repo in a browser tab, and the project in Android Studio, **before** recording. No loading screens on camera.
- [ ] In Android Studio, pre-open the four files you point at: `RecipeMatcher.java`, `RecipeMatch.java`, `DatabaseHelper.java`, `PantryAdapter.java`. Turn line numbers on.
- [ ] Bump the editor font size (`Ctrl + Shift + +`) so code is legible at 1080p.
- [ ] Record at **1080p minimum**, export **MP4 / H.264**. Silence notifications and Spotify.
- [ ] **Test your mic.** Narration throughout is compulsory — a silent recording is not accepted.
- [ ] Close VS Code and Spotify before starting the emulator — your PC has 7.8 GB RAM and the emulator needs headroom to stay smooth on camera.

**Rehearse once without recording.** The demo in Part 2 has a specific order — delete the cheddar, then undo, then edit the eggs. If you improvise, the recipe may not move in and out of the list the way the narration says it does.

Part 1 of 4 0:00 — 1:05

### GitHub walkthrough

Section 5.1: *open your GitHub repository and scroll through your commit/push history on screen, briefly narrating how the project evolved over time.*

0:00\
\~20s

Do

1. Start on the GitHub repo home page.
2. Scroll down the rendered README as you talk.

Say

Hi, I'm *\[your name\]*, student number 402309985, and this is my Mobile App Development 700 practical assignment: Smart Pantry Manager, an Android app written in Java that suggests recipes based strictly on the leftover ingredients you already have at home.

Starting with the repository. This is the public repo for the project — the README covers what the app does, which database I chose and why, and how to build and run it.

0:20\
\~45s

Do

1. Click the **commits** counter at the top of the file list.
2. Scroll the commit list slowly from oldest to newest — let the messages be readable.
3. Click one commit (*Implement RecipeMatcher strict-matching rule…*) to show the diff, then go back.

Say

Here's the commit history. The project was built up in layers rather than in one go.

The earliest commits are the foundation — the Gradle setup, the manifest, then the colours, theme and icons. After that the model classes: the pantry item, the recipe, and the recipe ingredient.

Then the three logic classes that do the actual matching, which I'll come back to in the code walkthrough. Then the database layer — the SQLiteOpenHelper and the repositories that wrap the CRUD operations.

And the screens went on top one at a time, each in its own commit: the pantry list, the add-and-edit form, the suggested recipes screen, the recipe book and detail screens, and finally settings and the README.

Part 2 of 4 1:05 — 3:50

### Live app demonstration

Section 5.1: *demonstrate every core feature working, including a full Create, Read, Update and Delete cycle on pantry items, and prove the strict-matching rule works correctly… Show the data still present after closing and reopening the app.*

1:05\
\~12s

Do

Launch the app on the emulator or device. Sit on the empty pantry screen.

Say

Here's the app on a fresh install. My pantry is empty — and instead of a blank screen, it tells me what to do: add the ingredients I already have.

1:17\
\~25s

Do — Create

1. Tap the **+** button.
2. Type `Egg` slowly so the autocomplete list appears, pick **Eggs**.
3. Quantity `6`, unit **piece(s)**. Leave expiry blank. **Save**.

Say

I'll add my first ingredient. The name field autocompletes from the names the recipe book actually uses, which keeps my spelling consistent with the recipes so the matching works.

I choose a quantity and a unit from the dropdown, the expiry date is optional, and I save. It's in the list, and there's a confirmation at the bottom. That's the Create in CRUD.

1:42\
\~20s

Do — Validation

1. Tap **+**, then tap **Save** immediately with the form empty.
2. Now type a name, set quantity to `0`, tap **Save** again.
3. Fix it to a real value, then **Cancel** out.

Say

The form validates before it writes anything. If I save with nothing filled in, every field tells me exactly what's wrong, all at once rather than one at a time.

And a quantity of zero is rejected — you can't have zero of an ingredient in your pantry.

2:02\
\~30s

Do

1. Add **Cheddar cheese**, `200` g.
2. Add **Butter**, `250` g.
3. Add **Salt**, `500` g.
4. Add **Milk**, `1` l — tap the expiry field and pick **a date two days from today**.

Say

I'll add a few more the same way — cheddar cheese, butter, salt.

For the milk I'll set an expiry date two days from now. You can see that row is flagged in amber, and a warning banner has appeared at the top of the list. That's the point of the app: use the things that are about to go off first.

2:32\
\~15s

Do — Read

1. Open the toolbar **sort** menu → **Expiry date**, then back to **Name**.
2. Tap the search icon, type `but`, then clear it.

Say

This list is the Read in CRUD — a RecyclerView bound straight to the database. I can sort by name, by expiry date, or by what I added most recently, and I can search it.

2:47\
\~23s

Do — the strict rule

1. Bottom navigation → **Suggested**.
2. Point at **Ready to cook now (1)** and the **Cheese Omelette** card.
3. Tap the **ⓘ** icon in the toolbar, let the rule dialog show, dismiss it.

Say

Now the Suggested Recipes screen. Out of the twenty recipes in the book, exactly one qualifies: Cheese Omelette. It needs eggs, cheddar, butter and salt, and I have all four — the badge confirms it.

The rule is strict. Every single ingredient has to be in the pantry, in at least the amount the recipe asks for.

3:10\
\~25s

Do — Delete, and prove it

1. Bottom navigation → **Pantry**.
2. Tap the bin icon on **Cheddar cheese** → confirm **Delete**.
3. Bottom navigation → **Suggested**.
4. Point at the now-empty strict list, then scroll to **Almost there**.

Say

Let me prove that. I'll delete the cheddar — that's the Delete in CRUD, with a confirmation first.

Back on Suggested, Cheese Omelette has gone from the suggestions. It hasn't disappeared entirely — it's dropped into the separate "Almost there" section, which tells me I'm one ingredient short and names it. That section is kept apart on purpose. Those are not suggestions; they'd still need a shopping trip.

3:35\
\~28s

Do — Update, and the quantity half

1. Go back to **Pantry** and re-add **Cheddar cheese**, `200` g.
2. Tap the **Eggs** row to open the edit form. Change `6` to `2`. **Save**.
3. Bottom navigation → **Suggested**. Cheese Omelette is gone again.
4. Back to **Pantry**, edit **Eggs** to `6`, return to **Suggested** — it's back.

Say

I'll put the cheddar back, and now the Update in CRUD. I'll tap the eggs row and change six eggs down to two. The recipe needs three.

Back on Suggested, Cheese Omelette is excluded again — even though I do still have eggs. That's the quantity half of the rule working, not just the ingredient name. Put it back to six, and the recipe returns.

4:03\
\~20s

Do

1. Tap the **Cheese Omelette** card. Scroll the detail screen through ingredients and method.
2. Bottom navigation → **Recipes**, scroll the book briefly.
3. Bottom navigation → **Settings**. Drag the expiry slider; point at the quantity switch.

Say

Tapping a recipe opens the detail screen — every required ingredient with a tick or a cross against my actual pantry, and then the method.

The Recipe Book tab shows all twenty recipes unfiltered, so I can read any of them. And Settings controls how soon counts as expiring soon, and has a switch that relaxes the rule to names only if I want that.

4:23\
\~15s

Do — Persistence

1. Open the recents/overview button and **swipe the app away** so it fully closes.
2. Tap the app icon to relaunch it.
3. Let the pantry list load with all five items still there.

Say

Finally, persistence. I'll close the app completely, not just minimise it — and reopen it.

Everything is still here, because it's read back out of the SQLite database on the device rather than held in memory.

Part 3 of 4 4:38 — 6:05

### Concept explanation, with the code open

Section 5.1: *with your code open, verbally explain — in your own words — three of the following… Point to the actual lines of code as you talk.* The three below are the strict-matching algorithm, the database end-to-end, and the RecyclerView and Adapter.

4:38\
\~35s

Do — concept 1 of 3

1. Switch to Android Studio, `logic/RecipeMatcher.java`.
2. Scroll so **line 154** (`evaluate`) is on screen. Put the cursor on each line as you name it: **159**, **160**, **173**, **208**.
3. Then open `model/RecipeMatch.java` at **line 59**.

Say

Now the code. First, the matching algorithm — `RecipeMatcher`, line 154, the `evaluate` method. This runs once for every ingredient a recipe requires, in three stages.

Stage one, line 159: find the pantry rows that are the same ingredient. It compares normalised keys rather than raw text, so "Tomatoes" in a recipe still matches "fresh tomato" in my pantry. If nothing matches, line 160 returns `MISSING` straight away.

Stage two, line 173: convert both amounts into the same base unit, so half a kilogram in my pantry covers a four-hundred-gram requirement.

Stage three, line 208: the pantry total has to be greater than or equal to what the recipe needs.

And the final decision is a single line — `RecipeMatch`, line 59: a recipe only qualifies if the missing count is zero. There's no partial credit anywhere in this.

5:13\
\~30s

Do — concept 2 of 3

1. Open `data/DatabaseHelper.java`; point at **line 141** (`onCreate`) and **line 193** (`seedRecipes`).
2. Open `data/PantryRepository.java`; point at **47**, **165**, **173**, then **204**.
3. Open `MainActivity.java` at **line 133** (`onResume`).

Say

Second, the database end to end. `DatabaseHelper` extends `SQLiteOpenHelper`. Its `onCreate`, line 141, runs once on first launch — it creates the three tables, then calls `seedRecipes` at line 193, which writes all twenty recipes inside a single transaction.

From there my Activities never touch SQL. They go through `PantryRepository` — insert at line 47, update at 165, delete at 173 — and `fromCursor` at line 204 turns a database row back into a `PantryItem` object.

And `MainActivity` re-reads the table in `onResume`, line 133. That's why the list is correct after I've been on another screen, and why it survives closing the app.

5:43\
\~22s

Do — concept 3 of 3

1. Open `adapter/PantryAdapter.java`.
2. Point at **line 78** (`onCreateViewHolder`), **line 159** (the ViewHolder class), then **line 85** (`onBindViewHolder`).

Say

Third, how the list actually draws. `PantryAdapter` has the three standard parts.

`onCreateViewHolder`, line 78, inflates one row layout. The `ViewHolder` at line 159 caches that row's views with `findViewById` once — that's the whole point of a RecyclerView, so scrolling doesn't re-walk the view tree on every frame.

And `onBindViewHolder`, line 85, pours one pantry item into a row that already exists. That's how a handful of views can display a list of any length.

optional\
\~13s

Do — only if you're under 6:15

Open `MainActivity.java` at **line 250** (`openEditForm`) and point at the `putExtra` on line 252. **Cut this beat if you're running long.**

Say

Navigation between screens is plain Intents. Here at line 250, tapping a row puts that item's database id into the Intent as an extra, and the edit form reads the id back and loads the row itself — so it can never show a stale copy.

Part 4 of 4 6:05 — 6:40

### Database justification

Section 5.1: *briefly explain why you chose SQLite, Firebase, or PostgreSQL for this app.*

6:05\
\~35s

Do

Scroll to the database section of the README, or just stay on `DatabaseHelper.java`. Talk to camera-off; no clicking needed.

Say

Last, why I chose SQLite over Firebase or PostgreSQL.

This app is single-user and offline. A pantry only matters on the phone standing in my kitchen — there's nothing to sync and nobody to share it with. So Firebase's real-time sync and accounts would add a network dependency and a sign-in, and buy me nothing here.

And the matching runs against the entire pantry at once. Locally that's one query and a few milliseconds. Behind a REST API in front of PostgreSQL it becomes a network round trip that can fail, on the one screen that has to feel instant.

SQLite also means the app ships with no permissions at all — no internet, no location. Thanks for watching.

## Coverage check — tick each after your first take

- [ ] Runtime is between **5:00 and 7:00**
- [ ] Commit history visibly scrolled on screen
- [ ] All four CRUD operations shown on pantry items
- [ ] A recipe **appeared and disappeared** from Suggested as ingredients changed
- [ ] Data still present after a full close and reopen
- [ ] Validation error shown on the form
- [ ] **Three** concepts explained with the cursor on real lines of code
- [ ] Database choice justified
- [ ] Your voice audible throughout; screen legible at 1080p
- [ ] Exported as MP4 / H.264, and the file plus source and report fit under **50 MB** in the ZIP

## Line numbers you point at — verify before recording

These were read from the committed files. If you edit any of these files before recording, re-check the numbers.

| Line | File | What it is |
| --- | --- | --- |
| 154 | logic/RecipeMatcher.java | `evaluate()` — the per-ingredient rule |
| 159 | logic/RecipeMatcher.java | Stage 1 — find matching pantry rows |
| 160 | logic/RecipeMatcher.java | Not in pantry → `MISSING` |
| 173 | logic/RecipeMatcher.java | Stage 2 — convert to a common base unit |
| 208 | logic/RecipeMatcher.java | Stage 3 — have ≥ need |
| 59 | model/RecipeMatch.java | `isCookableNow()` — missing count is zero |
| 141 | data/DatabaseHelper.java | `onCreate()` — create the three tables |
| 193 | data/DatabaseHelper.java | `seedRecipes()` — 20 recipes in one transaction |
| 47 | data/PantryRepository.java | `insert()` |
| 165 | data/PantryRepository.java | `update()` |
| 173 | data/PantryRepository.java | `delete()` |
| 204 | data/PantryRepository.java | `fromCursor()` — row → object |
| 133 | MainActivity.java | `onResume()` — reload from SQLite |
| 250 | MainActivity.java | `openEditForm()` — Intent + extra |
| 78 | adapter/PantryAdapter.java | `onCreateViewHolder()` |
| 85 | adapter/PantryAdapter.java | `onBindViewHolder()` |
| 159 | adapter/PantryAdapter.java | `PantryViewHolder` — cached `findViewById` |