package com.example.pp.service;

import com.example.pp.client.FeignClients;
import com.example.pp.config.PromoProperties;
import com.example.pp.dto.ClientDto;
import com.example.pp.dto.ClientResponseDto;
import com.example.pp.dto.SmsMessage;
import com.example.pp.exception.ClientsNotEligibleException;
import com.example.pp.exception.UpstreamUnavailableException;
import com.example.pp.mapper.ClientMapper;
import com.example.pp.repository.ClientsRepository;
import com.example.pp.entity.ClientEntity;
import feign.RetryableException;
import jakarta.transaction.Transactional;
import org.mapstruct.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientsService {

    private final FeignClients clients;
    private final PromoProperties promo;
    private final SmsProducer smsProducer;
    private final ClientsRepository clientsRepository;

    @Autowired
    public ClientsService(FeignClients clients, PromoProperties promo,
                          SmsProducer smsProducer, ClientsRepository clientsRepository) {

        this.clients = clients;
        this.promo = promo;
        this.smsProducer = smsProducer;
        this.clientsRepository = clientsRepository;
    }

    private List<ClientDto> requestClients() {
        return clients.getClients();
    }

    public ClientDto requestClientById(String clientId) {
        return clients.getClient(clientId);
    }

    private boolean currentFilterOk(ClientDto client) { //tested filteredClientsTest
        return client.getBirthday() != null
                && client.getBirthday().getMonthValue() == LocalDate.now().getMonthValue()
                && client.getPhone() != null
                && client.getPhone().charAt(client.getPhone().length() - 1) == '7';
    }

    private ClientEntity toNewEntity(ClientDto dto) {
        var e = new ClientEntity();
        e.setFullname(dto.getName() + " " + dto.getMiddleName());
        e.setPhone(dto.getPhone());
        e.setBirthday(dto.getBirthday());
        e.setMessageSend(false);
        return e;
    }

    @Transactional
    void upsertFilteredClients(List<ClientDto> dtos) {
        var toSave = new ArrayList<ClientEntity>();
        for (var dto : dtos) {
            var existing = clientsRepository.findByPhone(dto.getPhone());
            if (existing.isPresent()) {
                var e = existing.get();
                e.setFullname(dto.getName() + " " + dto.getMiddleName());
                e.setBirthday(dto.getBirthday());
                toSave.add(e);
            } else {
                toSave.add(toNewEntity(dto));
            }
        }
        if (!toSave.isEmpty()) {
            clientsRepository.saveAll(toSave);
        }
    }


    public List<ClientDto> filteredClients(List<ClientDto> clientsList) { //tested filteredClientsTest
        List<ClientDto> responseClients = clientsList.stream()
                .filter(client -> currentFilterOk(client))
                .collect(Collectors.toList());
        return responseClients;
    }

    @Scheduled(cron = "0 0 * * * *")
    public void getClientEveryHour() {
        var filtered = filteredClients(requestClients());
        upsertFilteredClients(filtered);
        smsJob();

    }

    public ClientDto getClientById(String clientId) {
        final ClientDto one;

        try {

            one = requestClientById(clientId);
        } catch (RetryableException exception) {
            throw new UpstreamUnavailableException(exception);
        }

        if (!currentFilterOk(one))
            throw new ClientsNotEligibleException();

        else {
            System.out.println(one);
            return one;
        }

    }

    public String textForSms(String fullname, int discount) {
        return fullname + ", в этом месяце для вас действует скидка " + discount + "%";
    }

    private SmsMessage sms(ClientEntity c) {
        String text = textForSms(c.getFullname(), promo.getDiscount());
        return new SmsMessage(c.getPhone(), text);
    }

    private void smsJob() {

        int nowHour = ZonedDateTime.now(ZoneId.of(promo.getZoneId())).getHour();
        if (nowHour >= promo.getStopHour()) {
            System.out.println("сейчас " + nowHour + " не отправляем!");
            return;
        }


        var toSent = clientsRepository.findAllByMessageSendFalse();
        if (toSent.isEmpty()) {
            System.out.println("клиентов в базе, которым нужно отправить смс, нет!");
            return;
        }

        List<ClientEntity> sentOk = new ArrayList<>();
        try {
            System.out.println("Клиенты для отправки:");
            toSent.forEach(System.out::println);

            toSent.forEach(client -> {
                var msg = sms(client);
                smsProducer.send(msg);
                client.setMessageSend(true);
                sentOk.add(client);

            });
        } catch (Exception e) {
            System.out.println("нет доставки в Kafka");
        }
        clientsRepository.saveAll(sentOk);
        System.out.println("Клиенты после отправки: ");
        sentOk.forEach(System.out::println);
    }


    public int sync() {
        var c = requestClients();
        upsertFilteredClients(filteredClients(c));
        return filteredClients(c).size();
    }

    public List<ClientEntity> getClientsForSentSms() {
        return clientsRepository.findAllByMessageSendFalse();
    }

    public List<ClientEntity> getClientsSmsSentOk() {
        return clientsRepository.findAllByMessageSendTrue();
    }

    @Transactional
    public ClientEntity  sentSmsByPhone(String phone) {//tested sentSmsByPhoneTest, sentSmsByPhoneExceptionTest
        //System.out.println("по телефону:");
        var c= clientsRepository.findByPhone(phone).orElseThrow(() ->
                new IllegalArgumentException("Клиент с телефоном " + phone + " не найден"));
        System.out.println(c);
        var msg = sms(c);
        System.out.println(msg);
         smsProducer.send(msg);
         c.setMessageSend(true);
         clientsRepository.save(c);
         return  c;
    }
}