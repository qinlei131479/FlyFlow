docker run -d  -p 26880:26880   -v /E/home/flyflow/static:/home/flyflow/static -v /E/home/flyflow/logs/:/home/flyflow/logs/ --restart always  --name flyflow-web-pro3 flyflow-web-pro3:1.0.1
