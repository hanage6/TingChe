@echo off
chcp 65001 >nul
echo ============================================
echo 车辆管理系统 - 数据库初始化
echo ============================================
echo.

set MYSQL_HOST=localhost
set MYSQL_PORT=3306
set MYSQL_USER=car_management_db
set MYSQL_PWD=car_management_db
set MYSQL_DB=car_management_db

echo 正在执行初始化 SQL 脚本...
mysql -h%MYSQL_HOST% -P%MYSQL_PORT% -u%MYSQL_USER% -p%MYSQL_PWD% %MYSQL_DB% < "src\main\resources\db\init-data.sql"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo 数据初始化成功!
    echo ============================================
    echo.
    echo 默认管理员账号:
    echo   用户名：admin
    echo   密码：123456
    echo.
) else (
    echo.
    echo ============================================
    echo 执行失败！请检查:
    echo 1. MySQL 服务是否启动
    echo 2. 数据库是否存在
    echo 3. 用户名密码是否正确
    echo ============================================
)

pause
