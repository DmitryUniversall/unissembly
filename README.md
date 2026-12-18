# unissembly

Ассемблер и интерпретатор учебной машины (вар 21).

## Запуск

Быстрый запуск
```bash
bash run-assambler.bash
```

```bash
bash run-interpreter.bash
```

Первый скрипт собирает `tests/programs/vector_1.yaml` в исполняемый `result/vector_1.bin`.
Второй выполняет программу и сохраняет дамп ячеек 100–105 в `result/vector_1.json`.

## Параметры

- `bash run.bash assemble`: `--source` YAML, `--output` исполняемый бинарник. `--test` выводит байты команд в терминал.
- `bash run.bash run`: `--input` исполняемый бинарник, `--dump` дамп в JSON. `--from` и `--to` задают диапазон адресов дампа (включительно)
