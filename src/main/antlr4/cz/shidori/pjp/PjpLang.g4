grammar PjpLang;

program
    : statement+ EOF ;

statement
    : SEMI                                                          # empty
    | primitiveType IDENTIFIER (COMMA IDENTIFIER)* SEMI             # declaration
    | expr SEMI                                                     # expression
    | READ_KEYWORD IDENTIFIER (COMMA IDENTIFIER)* SEMI              # read
    | WRITE_KEYWORD expr (COMMA expr)* SEMI                         # write
    | '{' statement* '}'                                            # block
    | IF_KEYWORD '(' expr ')' statement (ELSE_KEYWORD statement)?   # ifelse
    | WHILE_KEYWORD '(' expr ')' statement                          # while
    | FOPEN_KEYWORD IDENTIFIER STRING                               # fopen
    | FWRITE_KEYWORD IDENTIFIER expr (COMMA expr)* SEMI             # fwrite
    ;

expr
    : SUB expr                                # unaryMinus
    | NOT expr                                # not
    | expr op=(MUL | DIV | MOD) expr          # mulDivMod
    | expr op=(ADD | SUB | CONCAT) expr       # addSubCon
    | expr RELATIONAL expr                    # rel
    | expr COMPARISON expr                    # com
    | expr AND expr                           # and
    | expr OR expr                            # or
    | <assoc=right> IDENTIFIER ASSIGN expr    # assignment
    | '(' expr ')'                            # parens
    | INT                                     # int
    | FLOAT                                   # float
    | BOOL                                    # bool
    | STRING                                  # string
    | IDENTIFIER                              # id
    ;

primitiveType
    : type=INT_KEYWORD
    | type=FLOAT_KEYWORD
    | type=BOOL_KEYWORD
    | type=STRING_KEYWORD
    | type=FILE_KEYWORD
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

FOPEN_KEYWORD: 'fopen';
FWRITE_KEYWORD: 'fwrite';

FILE_KEYWORD: 'FILE';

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