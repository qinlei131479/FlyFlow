# 使用官方的Java运行时作为父镜像
FROM openjdk:21
#定义时区参数
ENV TZ=Asia/Shanghai
#设置时区
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo '$TZ' > /etc/timezone

# 设置工作目录
WORKDIR /app

# 将本地jar包复制到容器中
COPY  flyflow-web.jar app.jar

##复制字体文件
COPY syht.otf /usr/share/fonts/
COPY simsun.ttc /usr/share/fonts/

RUN   fc-cache -vf

# 设置容器启动时执行的命令
ENTRYPOINT ["java","-jar","/app/app.jar","-Dfile.encoding=utf-8","--spring.profiles.active=pro3-ui"]

# 暴露应用端口
EXPOSE 8080
