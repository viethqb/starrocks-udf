FROM nginx:1.27-alpine

COPY target/starrocks-udf-1.0.0.jar /usr/share/nginx/html/starrocks-udf-1.0.0.jar

RUN printf 'server {\n\
    listen 80;\n\
    server_name _;\n\
    location / {\n\
        root /usr/share/nginx/html;\n\
        autoindex on;\n\
        add_header Cache-Control "public, max-age=3600";\n\
    }\n\
}\n' > /etc/nginx/conf.d/default.conf

EXPOSE 80
