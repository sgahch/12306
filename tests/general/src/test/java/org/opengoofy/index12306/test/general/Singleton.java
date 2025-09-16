package org.opengoofy.index12306.test.general;


//单例模式的双重检查锁（DCL）
public class Singleton{
    private static Singleton instance;

    public static Singleton getInstance(){
        if(instance==null){
            synchronized(Singleton.class){
                if(instance==null){
                    instance=new Singleton();
                }
            }
        }
        return instance;
    }

}