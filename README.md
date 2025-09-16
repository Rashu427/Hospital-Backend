## Docker Commands to build, push, pull and run the project

### Build the image
docker build -t ankusaini2802/sumaitri:sum-backend-latest --platform linux/amd64 -f ./Dockerfile .

### Push docker image to repo
docker push ankusaini2802/sumaitri:sum-backend-latest

### Pull the image from repo
docker push ankusaini2802/sumaitri:sum-backend-latest

### Docker Run command
docker run -d -p 8087:8087 --env-file ./.env -t ankusaini2802/sumaitri:sum-backend-latest