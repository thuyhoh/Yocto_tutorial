CC ?= ${CC}
CFLAGS ?= ${CFLAGS}

TARGET = main

MAIN_SRC = $(TARGET).c
MAIN_OBJ = $(MAIN_SRC:.c=.o)

all: $(TARGET)

$(TARGET): $(MAIN_OBJ)
	$(CC) $(CFLAGS) $(LDFLAGS) $^ -o $@ -Wl,--hash-style=gnu 

$(MAIN_OBJ): $(MAIN_SRC)
	$(CC) $(CFLAGS) -c $< -o $@


install: $(TARGET)
	install -d $(DESTDIR)$(BINDIR)
	install -m 0755 $(TARGET) $(DESTDIR)$(BINDIR)/$(TARGET)

clean:
	rm -f $(MAIN_OBJ) $(TARGET)

.PHONY: all install clean