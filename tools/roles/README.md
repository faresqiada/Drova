# Role assignment

The app reads a user's role in two places, and both have to agree:

| Where | What | Used by |
| --- | --- | --- |
| Firebase Auth custom claims | `role`, `admin` | `firestore.rules` (every read/write is gated on `request.auth.token.role`) |
| Firestore `/users/{uid}` | `role` | the app, which resolves authorization from that document |

## What you need

1. A service account JSON with **Firebase Authentication Admin** and **Cloud Datastore User**.
2. `export GOOGLE_APPLICATION_CREDENTIALS=/path/to/service-account.json`
3. The Firebase project id.

## Run

```bash
# always dry first - prints what would change, writes nothing
node tools/roles/assign-roles.mjs --project <project-id> --file tools/roles/roles.json

# then commit it
node tools/roles/assign-roles.mjs --project <project-id> --file tools/roles/roles.json --apply
```

## Safety

- The plan carries a `protected` list. Any account on it is refused, and the whole run stops
  before a single write. The owner's account is on that list, so this script can never change his role.
- Dry run is the default; `--apply` is required to write.
- The script only writes `role` (+ optional `admin`) - it never touches passwords, email, or any other field.
- After a role change the user has to sign in again for the new claims to reach the rules.
