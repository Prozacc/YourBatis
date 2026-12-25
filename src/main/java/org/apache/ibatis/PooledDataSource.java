package org.apache.ibatis;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.LinkedList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

import static java.time.LocalTime.now;

public class PooledDataSource implements DataSource {

    private final UnpooledDataSource delegate = new UnpooledDataSource();  // 建立连接
    private final LinkedList<Connection> idle = new LinkedList<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private int total = 0;
    private final int maxsize = 2;

    public void setProperties(String driver, String url, String username, String password) {
        delegate.setProperties(driver, url, username, password);
    }
    @Override
    public Connection getConnection() throws SQLException {
        System.out.println(now() + " [" + Thread.currentThread().getName() + "] 尝试获取锁");
        lock.lock();
        System.out.println(now() + " [" + Thread.currentThread().getName() + "] 拿到锁");
        try {
            while (true) {
                while (!idle.isEmpty()) {
                    Connection real = idle.removeFirst();
                    if (real.isValid(1)) {
                        System.out.println(now() + " [" + Thread.currentThread().getName() + "] 复用空闲连接, idle=" + idle.size() + ", total=" + total);
                        return wrap(real);
                    }
                    real.close();
                    total --;
                }
                if (total < maxsize) {
                    total ++;
                    System.out.println(now() + " [" + Thread.currentThread().getName() + "] 新建连接, total=" + total);
                    try {
                        return wrap(delegate.getConnection());
                    } catch (SQLException e) {
                        total --;
                        throw e;
                    }
                }
                System.out.println(now() + " [" + Thread.currentThread().getName() + "] 池满(idle=0,total=" + total + ")，释放锁并等待...");
                notEmpty.await();
                System.out.println(now() + " [" + Thread.currentThread().getName() + "] 被唤醒，重新抢锁检查");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("等待连接被中断", e);
        } finally {
            System.out.println(Thread.currentThread().getName() + "释放锁");
            lock.unlock();
        }
    }

    private Connection wrap(Connection real) {
        /**
         * 动态代理 在不改变原类、也不改调用方代码的前提下，返回一个同样实现 Connection 接口的新对象
         */
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class[]{Connection.class},
                (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        recycle(real);
                        return null;
                    }
                    return method.invoke(real, args);
                }
                );
    }

    private void recycle(Connection real) throws SQLException {
        try {
            if (!real.getAutoCommit()) {
                // 丢弃未提交的事务
                real.rollback();
                real.setAutoCommit(true);
            }
        } catch (SQLException ignored) {
            lock.lock();
            System.out.println(Thread.currentThread().getName() + "拿到了锁");
            try {
                total --;
                System.out.println(Thread.currentThread().getName() + "释放线程，并唤醒");
                notEmpty.signalAll();
            } finally {
                lock.unlock();
                System.out.println(Thread.currentThread().getName() + "释放了锁");
            }
            return;
        }
        lock.lock();
        System.out.println(Thread.currentThread().getName() + "拿到了锁");
        try {
            idle.addLast(real);
            System.out.println(Thread.currentThread().getName() + "唤醒");
            notEmpty.signal();
        } finally {
            lock.unlock();
            System.out.println(Thread.currentThread().getName() + "释放了锁");
        }
    }
    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        String url = delegate.getUrl();
        try {
            Class.forName(delegate.getDriver());
        } catch (ClassNotFoundException e) {
            throw new SQLException("找不到驱动：" + delegate.getDriver(), e);
        }
        return DriverManager.getConnection(url, username, password);
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return null;
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {

    }

    @Override
    public void setLoginTimeout(int seconds) throws SQLException {

    }

    @Override
    public int getLoginTimeout() throws SQLException {
        return 0;
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return null;
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return null;
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return false;
    }
}
