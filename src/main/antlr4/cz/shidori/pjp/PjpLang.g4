grammar PjpLang;

program
    : statement+ EOF ;

statement
    : SEMI                                                                                  # empty
    | primitiveType id_decl (COMMA id_decl)* SEMI                                           # declaration
    | expr SEMI                                                                             # expression
    | READ_KEYWORD IDENTIFIER (COMMA IDENTIFIER)* SEMI                                      # read
    | WRITE_KEYWORD expr (COMMA expr)* SEMI                                                 # write
    | '{' statement* '}'                                                                    # block
    | IF_KEYWORD '(' expr ')' statement (ELSE_KEYWORD statement)?                           # ifelse
    | WHILE_KEYWORD '(' expr ')' statement                                                  # while
    ;

id_decl
    : IDENTIFIER ('[' expr ']')?
    ;

expr
    : SUB expr                                                  # unaryMinus
    | NOT expr                                                  # not
    | expr op=(MUL | DIV | MOD) expr                            # mulDivMod
    | expr op=(ADD | SUB | CONCAT) expr                         # addSubCon
    | expr RELATIONAL expr                                      # rel
    | expr COMPARISON expr                                      # com
    | expr AND expr                                             # and
    | expr OR expr                                              # or
    | <assoc=right> id_decl ASSIGN expr                         # assignment
    | '(' expr ')'                                              # parens
    | INT                                                       # int
    | FLOAT                                                     # float
    | BOOL                                                      # bool
    | STRING                                                    # string
    | id_decl                                                   # id
    ;

primitiveType
    : type=INT_KEYWORD
    | type=FLOAT_KEYWORD
    | type=BOOL_KEYWORD
    | type=STRING_KEYWORD
    ;

READ_KEYWORD: 'read' ;
WRITE_KEYWORD: 'write' ;
IF_KEYWORD: 'if' ;
ELSE_KEYWORD: 'else' ;
WHILE_KEYWORD: 'while' ;

INT_KEYWORD : 'int';
FLOAT_KEYWORD : 'float';
BOOL_KEYWORD: 'bool';
STRING_KEYWORD: 'string';

SEMI: ';';
COMMA: ',';
MUL : '*' ;
DIV : '/' ;
ADD : '+' ;
SUB : '-' ;
MOD : '%' ;
ASSIGN: '=' ;
NOT: '!' ;
RELATIONAL: '<' | '>' ;
COMPARISON: '==' | '!=' ;
AND: '&&' ;
OR: '||' ;
CONCAT : '.' ;
BOOL: 'true' | 'false' ;
IDENTIFIER : [a-zA-Z][a-zA-Z0-9]* ;
FLOAT : [0-9]+'.'[0-9]+ ;
INT : [0-9]+ ;
STRING: '"' StringCharacter* '"' ;

fragment StringCharacter: ~["\\\r\n] | '\\' [btnfr"'\\] ;

WS: [ \t\r\n\u000C]+ -> skip ;
COMMENT: '/*' .*? '*/' -> skip ;
LINE_COMMENT: '//' ~[\r\n]* -> skip ;