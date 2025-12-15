package com.motiveschina.erp.framework.utils;

import cn.hutool.extra.spring.SpringUtil;
import lombok.Cleanup;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.Reader;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.NClob;

@Service
public class JpaLobUtils {

    public Blob createBlob(byte[] bytes) {
        @Cleanup
        var session = SpringUtil.getBean(SessionFactory.class).openSession();
        return session.getLobHelper().createBlob(bytes);
    }

    public Blob createBlob(InputStream stream, long length) {
        @Cleanup
        var session = SpringUtil.getBean(SessionFactory.class).openSession();
        return session.getLobHelper().createBlob(stream, length);
    }

    public Clob createClob(String string) {
        @Cleanup
        var session = SpringUtil.getBean(SessionFactory.class).openSession();
        return session.getLobHelper().createClob(string);
    }

    public Clob createClob(Reader reader, long length) {
        @Cleanup
        var session = SpringUtil.getBean(SessionFactory.class).openSession();
        return session.getLobHelper().createClob(reader, length);
    }

    public NClob createNClob(String string) {
        @Cleanup
        var session = SpringUtil.getBean(SessionFactory.class).openSession();
        return session.getLobHelper().createNClob(string);
    }

    public NClob createNClob(Reader reader, long length) {
        @Cleanup
        var session = SpringUtil.getBean(SessionFactory.class).openSession();
        return session.getLobHelper().createNClob(reader, length);
    }
}
