#!/data/data/com.termux/files/usr/bin/bash
# ALiTA AI - Termux: GitHub par push karo aur APK build hone do
# Use: bash github-push.sh USERNAME REPO_NAME
# Token: env mein na dalo, prompt par paste karo (history mein save nahi hota)
set -e
USER_NAME="$1"; REPO="$2"
if [ -z "$USER_NAME" ] || [ -z "$REPO" ]; then
  echo "Use: bash github-push.sh USERNAME REPO_NAME"; exit 1
fi
pkg install -y git gh >/dev/null
read -rsp "GitHub token paste karo (screen par nahi dikhega): " TOKEN; echo
echo "$TOKEN" | gh auth login --with-token
unset TOKEN
git init -q 2>/dev/null || true
git branch -M main
git add -A
git commit -qm "ALiTA AI v0.3 + GitHub Actions APK build" || echo "Commit pehle se hai"
gh repo create "$USER_NAME/$REPO" --private --source=. --remote=origin --push 2>/dev/null \
  || { git remote get-url origin >/dev/null 2>&1 || git remote add origin "https://github.com/$USER_NAME/$REPO.git"; git push -u origin main; }
echo "Done. Actions tab kholo: https://github.com/$USER_NAME/$REPO/actions"
