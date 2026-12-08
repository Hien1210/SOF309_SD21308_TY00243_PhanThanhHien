package com.poly.sof309.testng.support;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * =========================================================================
 * [TestNG - Servlet Test] Gồm 2 kỹ thuật reflection dùng chung cho các
 * test tầng Servlet:
 *
 * 1. injectField(...): gán thẳng 1 field private của servlet (vd:
 *    accountService) bằng 1 mock Mockito - vì các servlet GameNest lấy
 *    Service qua field cứng (private final, khởi tạo ngay khi khai báo),
 *    không có constructor nào nhận Service để inject trực tiếp.
 *
 * 2. invokeDoPost(...)/invokeDoGet(...): gọi thẳng method doPost()/doGet()
 *    của servlet qua reflection - vì 2 method này khai báo `protected`
 *    (kế thừa đúng chuẩn Servlet API từ HttpServlet), trong khi package
 *    test (com.poly.sof309.testng) khác package servlet thật
 *    (com.gamenest.controller...) - theo quy tắc truy cập protected của
 *    Java (chỉ cho phép cùng package hoặc lớp con), không gọi trực tiếp
 *    được. Dùng reflection để vòng qua giới hạn này.
 *
 * Cả 2 kỹ thuật đều KHÔNG cần đổi access modifier hay thêm constructor
 * nào trong src/main/ - tuyệt đối không tự ý sửa code phần DEV, đúng
 * nguyên tắc của đề bài.
 * =========================================================================
 */
public final class ServletTestSupport {

    private ServletTestSupport() {
    }

    public static void injectField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    public static void invokeDoPost(Object servlet, HttpServletRequest request, HttpServletResponse response) throws Exception {
        invoke(servlet, "doPost", request, response);
    }

    public static void invokeDoGet(Object servlet, HttpServletRequest request, HttpServletResponse response) throws Exception {
        invoke(servlet, "doGet", request, response);
    }

    private static void invoke(Object servlet, String methodName, HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        try {
            Method method = servlet.getClass()
                    .getDeclaredMethod(methodName, HttpServletRequest.class, HttpServletResponse.class);
            method.setAccessible(true);
            method.invoke(servlet, request, response);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception) {
                throw (Exception) e.getCause();
            }
            throw e;
        }
    }
}
