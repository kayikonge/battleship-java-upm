# GitHub Publishing Checklist

Before making this repository public:

- [ ] Confirm the course rules allow publication of the source code.
- [ ] Get agreement from teammates before publishing group work or adding their names.
- [ ] Check the redistribution terms for `Battleship-1.11.jar` and `externals-5.1.jar`. They are intentionally ignored by Git.
- [ ] Keep `data/` out of Git. It may contain LDAP-derived identifiers and player scores.
- [ ] Do not add old `datos.txt`, `list_raw.txt` copies with user records, score files, logs or credentials.
- [ ] Do not add IDE metadata, compiled output, or the nested duplicate ZIP.
- [ ] Review screenshots and documents for names, student IDs, email addresses and other personal data.
- [ ] Add a license only if the team has the rights to license the code and agrees on the license.
- [ ] Verify `mvn clean test` locally after placing the course JARs in `libs/`.

The included course JARs are present only in this local review ZIP to make local testing possible. `.gitignore` excludes them from normal Git staging. A fresh GitHub clone needs the course-provided JARs added locally before it can build.
