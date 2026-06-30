package org.mycompany.something_service.exception;


import org.mycompany.something_service.enums.ErrorCode;

import java.util.List;


public class DuplicatedException extends RuntimeException {

    private final ErrorCode error;
    private final List<String> field;

    public DuplicatedException(ErrorCode error, List<String> field) {
        super("Data duplicated");
        this.error = error;
        this.field = field;
    }

//    private static List<String> buildMessage(ErrorCode error, List<String> field) {
//        return field.stream()
//                .map(error::format)
//                .toList();
//    }
    public List<String> getErrors(){
        return field.stream()
                .map(error::format)
                .toList();
    }

}
