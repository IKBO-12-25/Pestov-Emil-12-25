grammar ConfigLang;

@header {
package com.r.parser;
}

program
    : constDecl* value? EOF
    ;

constDecl
    : 'def' NAME ':=' value
    ;

value
    : NUMBER          # NumberValue
    | STRING          # StringValue
    | array           # ArrayValue
    | dict            # DictValue
    | constEval       # ConstEvalValue
    ;

array
    : '({' (value (',' value)* ','?)? '})'
    ;

dict
    : 'begin' dictEntry* 'end'
    ;

dictEntry
    : NAME ':' value ';'
    ;

constEval
    : '.[' NAME '].'
    ;

NUMBER
    : [+-]? [0-9]+ '.' [0-9]+
    ;

STRING
    : '\'' (~['\r\n])* '\''
    ;

NAME
    : [_a-zA-Z]+
    ;

COMMENT
    : '|#' .*? '#|' -> skip
    ;

WS
    : [ \t\r\n]+ -> skip
    ;