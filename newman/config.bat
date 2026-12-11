@echo off
set "POSTMAN_COLLECTION=gmud.postman_collection.json"
set "JWT_SECRET=Docker-K8S-Debian#2027!Ganhar)Muito_$$$!!!Loester-Lindo-TKD@@"

if not defined POSTMAN_BASE_URL (
    if defined GITHUB_ACTIONS (
        set "POSTMAN_BASE_URL=http://backend:8080"
    ) else (
        set "POSTMAN_BASE_URL=http://localhost:8080"
    )
)