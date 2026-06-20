## Библиотека иммитацинного моделирования взаимодействующих конечных автоматов
Данная библиотека позволяет создавать декларативно модели взаимодействующих конечных автоматов
а так-же моделировать их работу
## Технологии 
* Java 17
* Desmo-j 2.5.1
* Maven 3.9.12
* OpenXes 2.16
* Spex 1.0
## Установка
Склонируйте репозиторий

~~~~
git clone https://git.cs.hse.ru/edu/sse/2025_26/term-papers/Artyom-Sukhov-ardesukhov.git
cd Artyom-Sukhov-ardesukhov
~~~~
Соберите jar файл с помощью maven
~~~~
mvn package
~~~~
Jar файл будет находится в директории target

## Пример использования
### 1. Создание событий и контекстов
Создайте перечисление событий а так-же класс контекста
~~~~
enum Events12{
    REQ,
    ACK
}

enum Events21{
    ALARM,
    DONE
}

class Context1{}

class Context2{}
~~~~
### 2. Создание каналов
Создайте каналы для взаимодействия между автоматами.
В качестве типа нужно указывать enum событий которые будут передаваться по каналу
~~~~
Channel<Integer> channel1 = new ChannelImpl<>("channel1");
Channel<Integer> channel2 = new ChannelImpl<>("channel1");
~~~~
### 3. Создание моделей
### 3.1 Обход автомата через Threads
Далее создайте модели автоматов.
Они создаются декларативно через класс CommunicationFSMBuilder

Создание взаимодействующего конечного автомата cfsm1
~~~~
CommunicationFiniteStateMachineImpl<Events21, Context1> cfsm1 = CommunicationFSMBuilder.<Events21, Context1>builder()
                .initialState("Ready")
                    .addTransition()
                        .to("Wait")
                        .sendTo(channel1, 1)
                        .onEvent(Events21.SEND_TO_FSM_1)
                        .withDelay(5, TimeUnit.MINUTES)
                    .endConfigure()
                .addTransition()
                        .to("Register")
                        .listenOn(channel2,1)
                        .withDelay(5, TimeUnit.MINUTES)
                        .onEvent(Events21.DONE)
                    .endConfigure()
                .buildState()
                .state("Wait")
                    .addTransition()
                        .to("Ready")
                        .listenOn(channel2,1)
                        .withDelay(5, TimeUnit.MINUTES)
                        .onEvent(Events21.DONE)
                    .endConfigure()
                .buildState()
                .state("Register")
                    .addTransition()
                        .to("Ready")
                        .sendTo(channel1, 1)
                        .onEvent(Events21.SEND_TO_FSM_1)
                    .endConfigure()
                .buildState()
                .build();
~~~~
Создание взаимодействующего конечного автомата cfsm2

~~~~
CommunicationFiniteStateMachineImpl<Events12, Context2> cfsm2 = CommunicationFSMBuilder.<Events12, Context2>builder()
                .initialState("Idle")
                    .addTransition()
                        .to("Service")
                        .listenOn(channel1,1)
                        .onEvent(Events12.REQ)
                        .withDelay(5, TimeUnit.MINUTES)
                    .endConfigure()
                .buildState()
                .state("Service")
                    .addTransition()
                        .to("Idle")
                        .sendTo(channel2, 1)
                        .onEvent(Events12.SEND_TO_FSM_2)
                        .withDelay(5, TimeUnit.MINUTES)
                    .endConfigure()
                    .addTransition()
                        .to("Fault")
                        .sendTo(channel2, 1)
                        .onEvent(Events12.SEND_TO_FSM_2)
                        .withDelay(5, TimeUnit.MINUTES)
                    .endConfigure()
                .buildState()
                .state("Fault")
                    .addTransition()
                        .to("Idle")
                        .listenOn(channel1,1)
                        .withDelay(5, TimeUnit.MINUTES)
                        .onEvent(Events12.ACK)
                    .endConfigure()
                .buildState()
            .build();
~~~~
В качестве синхронизации по тикам при использовании моделирования через Threads (fsm.api.playback.realtime)
предлагается использоват CyclicBarrier. Синхронизация не обязательна и предусмотрен вариант асинхронного взаимодействия

~~~~
CyclicBarrier barrier = new CyclicBarrier(2);
~~~~

Далее слеудет создать раннеры.
~~~~
CFSMRunner<Events21, Context1> fsmRunner1 = new CFSMRunner<>(cfsm1, new Context1(), barrier );
CFSMRunner<Events12, Context2> fsmRunner2 = new CFSMRunner<>(cfsm2, new Context2(), barrier );
~~~~
Запустим наши модели с разницей в 2 секунды, чтобы один из каналов получил сообщение и оба автомата не ушли в deadlock
~~~~
fsmRunner1.start();

Thread.sleep(2000);

fsmRunner2.start();

Thread.sleep(10000);

fsmRunner1.stop();
fsmRunner2.stop();
~~~~

### 3.2 Создание имитационной модели 
Для создания имитационной модели нужно использовать классы директории api/playback/modelling. Для начала нужно создать модели автоматов (можно использовать модели из п.3.1)
Далее нужно создать модель для прогона автоматов и привязать его к эксперементу.
~~~~
ModelRunner modelRunner = new ModelRunner("Model runner name",true,false);

Experiment experiment = new Experiment("Experiment of test model",false); // флаг false отключает создание дефолтных отчётов моделирования

modelRunner.connectToExperiment(experiment);
~~~~
Далее нужно запланировать запуск моделей относительного модельного времени
~~~~
modelRunner.scheduleProcess(cfsm1,new Context1(),"Process 1",new TimeSpan(1,TimeUnit.MILLISECONDS));
modelRunner.scheduleProcess(cfsm2,new Context2(),"Process 2",new TimeSpan(4,TimeUnit.MILLISECONDS));
~~~~
Затем идёт настройка и запуск эксперемента
~~~~
experiment.stop(new TimeInstant(85, TimeUnit.MINUTES)); // выставляем время завершения эксперемента
experiment.traceOn(new TimeInstant(0)); // начало трассировки
experiment.setShowProgressBar(false); // не показывать програсс бар
experiment.setSilent(true);

experiment.start(); // начать эксперемента

experiment.finish(); // завершить эксперемент
~~~~

### 3.3 Логирование моделирования
Для процесса логирования достаточно поставить флаг true при создании модели. Для выгрузки трассы после завершения эксперемента выполните
следующую команду

~~~~
new XesLogger().createXesFile(modelRunner,"fileName.xes");
~~~~

### 4. Чтение конфигурации из SCXML
Библиотека также поддерживает загрузку моделей описанных в формате SCXML

Ниже представлен пример конфигурации системы ВКА

~~~~
<?xml version="1.0" encoding="UTF-8"?>
<system xmlns:chan="urn:fsm:channel:1.0">
    <chan:channels>
        <chan:channel id="ch_sg" type="integer" capacity="0"/>
        <chan:channel id="ch_gc" type="integer" capacity="0"/>
        <chan:channel id="ch_cg" type="integer" capacity="0"/>
    </chan:channels>
    
<!-- Sensor -->
<scxml xmlns="http://www.w3.org/2005/07/scxml"
    id="sensor"
    initial="State_0"
    version="1.0">
    <state id="State_0">
        <transition
            event="SEND_DATA"
            target="State_1"
            chan:send="ch_sg"
            chan:value="1"/>
    </state>
    
    <state id="State_1">
        <transition
            event="TRANSIT_EVENT"
            target="State_0"
            chan:delay="PT0.1S"/>
    </state>
</scxml>

<!-- Gateway -->
<scxml xmlns="http://www.w3.org/2005/07/scxml"
    id="gateway"
    initial="State_0"
    version="1.0">
    <state id="State_0">
        <transition
            event="RECEIVE_DATA"
            target="State_1"
            cond="_event.data.channel == 'ch_sg' and _event.data.value == 1"
            chan:listen="ch_sg"
            chan:expected="1"
            chan:delay="PT0.1S"/>
    </state>
    <state id="State_1">
        <transition
            event="FORWARD_DATA"
            target="State_2"
            chan:send="ch_gc"
            chan:value="1"
            chan:delay="PT0.2S"/>
    </state>
    <state id="State_2">
    <transition
        event="RECEIVE_ACK"
        target="State_0"
        cond="_event.data.channel == 'ch_cg' and _event.data.value == 2"
        chan:listen="ch_cg"
        chan:expected="2"
        chan:delay="PT0.5S"/>
    </state>
</scxml>

<!-- Cloud -->
<scxml xmlns="http://www.w3.org/2005/07/scxml"
    id="cloud"
    initial="State_0"
    version="1.0">
    <state id="State_0">
        <transition
            event="RECEIVE_FORWARD"
            target="State_1"
            cond="_event.data.channel == 'ch_gc' and _event.data.value == 1"
            chan:listen="ch_gc"
            chan:expected="1"
            chan:delay="PT0.5S"/>
    </state>
    <state id="State_1">
    <transition
        event="SEND_ACK"
        target="State_0"
        chan:send="ch_cg"
        chan:value="2"
        chan:delay="PT0.3S"/>
    </state>
    </scxml>
</system>
~~~~
Так-же ниже представлен пример программы для парсинга scxml и запуска моделирования

~~~~
import desmoj.core.simulator.Experiment;
import desmoj.core.simulator.TimeInstant;
import desmoj.core.simulator.TimeSpan;
import fsm.api.playback.modelling.ModelRunner;
import fsm.core.CommunicationFiniteStateMachineImpl;
import fsm.scxml.SCXMLParser;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class ExampleClass {
    public static void main(String[] args) {
        SCXMLParser parser = new SCXMLParser();
        List<CommunicationFiniteStateMachineImpl> fsms;

        try {
            fsms = parser.parse("filePath.scxml");
        } catch (Exception e) {
            System.out.println("Ошибка парсинга файла: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        ModelRunner modelRunner = new ModelRunner("Runner model example", true, false);
        Experiment experiment = new Experiment("Experiment", false);
        modelRunner.connectToExperiment(experiment);


        int t = 1;
        for (CommunicationFiniteStateMachineImpl fsm : fsms) {
            modelRunner.scheduleProcess(fsm, null, fsm.getName(), new TimeSpan(t, TimeUnit.MILLISECONDS));
            t+=3;
        }

        experiment.stop(new TimeInstant(1, TimeUnit.DAYS));

        experiment.setShowProgressBar(false);

        long start = System.currentTimeMillis();
        experiment.start();
        long end = System.currentTimeMillis();

        System.out.println("Затрачено времени на расчет: " + (end - start) / 1000.0 + " с");
        experiment.finish();

        modelRunner.getLogger().createXesFile("savePath.xes");
        modelRunner.getLogger().printLogStat(modelRunner);
    }
}
~~~~ 