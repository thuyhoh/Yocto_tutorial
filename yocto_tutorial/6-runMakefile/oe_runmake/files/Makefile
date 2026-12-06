CC ?= ${CC}
CFLAGS ?= ${CFLAGS}

MATH_LIB_SRC = adv-math-lib.c
CALC_SRC = adv-calculator.c

MATH_LIB_OBJS = $(MATH_LIB_SRC:.c=.o)
CALC_OBJS = $(CALC_SRC:.c=.o)

TARGET = adv-calculator

all: $(TARGET)

$(TARGET): $(CALC_OBJS) $(MATH_LIB_OBJS)
	$(CC) $(CFLAGS) $(LDFLAGS) $^ -o $@ -WlL,--hash-style=gnu 

$(MATH_LIB_OBJ): $(MATH_LIB_SRC)
	$(CC) $(CFLAGS) -c $< -o $@

$(CALC_OBJ): $(CALC_SRC)
	$(CC) $(CFLAGS) -c $< -o $@

install: $(TARGET)
	install -d $(DESTDIR)$(BINDIR)
	install -m 0755 $(TARGET) $(DESTDIR)$(BINDIR)/$(TARGET)

clean:
	rm -f $(LIB_OBJS) $(APP_OBJS) $(LIB) $(TARGET)

.PHONY: all install clean
