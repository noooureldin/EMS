# How we work (keep it simple)

First time only:
    git clone https://github.com/noooureldin/EMS.git

Every time you finish a piece of work:
    git pull --rebase
    git add .
    git commit -m "short description of what you did"
    git push

Two rules:
1. Always run git pull --rebase before git push.
2. Only edit your own classes. Need to change someone else's file? Tell them first.

If push is rejected: someone pushed before you. Run git pull --rebase, then git push again.
If you see a conflict and are stuck: stop and message the group, do not force anything.

Run the app:  scripts/run.sh   (or build it from your IDE)
