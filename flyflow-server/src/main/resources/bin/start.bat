
docker build -t flyflow_pro3_ui:1.0.1 .

docker run -it --name flyflow_pro3_ui  -p 46880:46880 -v /e/home/flyflow:/home/flyflow  -d flyflow_pro3_ui:1.0.1
