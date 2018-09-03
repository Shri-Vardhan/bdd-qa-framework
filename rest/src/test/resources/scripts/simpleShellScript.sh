#!/usr/bin/env bash
# example for Arthimetic operators
a=10
b=20

SUM=`expr $a + $b`
PROD=`expr $a \* $b`
QUO=`expr $b / $a`

echo "sum of two number $a and $b is --> " $SUM
echo "product of two number $a and $b --> " $PROD
echo "Quotient when $b divided by $a  --> " $QUO

if [ $a \< $b ]
then
        echo "$a is less than $b"
fi

if [ $a != $b ]
then
        echo "$a is not equal to $b"
fi


echo "Branch Name "${BRANCH_NAME}
