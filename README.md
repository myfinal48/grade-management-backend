# grade-management-backend
This repository is dedicated to the grade management backend project.

## setup steps

 clone repository if not done before
```
git clone git@github.com:48-projects/grade-management-backend.git
```

 pull repository updates (from develop branch) 
```
git pull --rebase origin develop
```

 create .env file with basic configurations from env.template 
```
cp env.template .env
```

# add the .env file to be recognised as .env file by your ide for the project
```
conf. differents ways to link .env file with a spring boot project in your ide (intelij or vscode)
```

 build minio image to allow backend launch (skip if already build)
```
docker-compose up minio -d --build
```

 launch minio without build it or open docker desktop and run minio service within
```
docker-compose up minio -d
```

 once done with previouis steps just open minio in your browser
```
http://localhost:9001
```

 once done with previouis steps just launch project in your ide (open project in browser on this port : 8888)
```
http://localhost:8888/swagger-ui/index.html#/
```

 left us comments please about how to improve steps thanks