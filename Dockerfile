FROM ubuntu:latest
LABEL authors="Apple"

ENTRYPOINT ["top", "-b"]