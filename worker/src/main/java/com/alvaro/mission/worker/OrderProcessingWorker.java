package com.alvaro.mission.worker;

import com.alvaro.mission.service.CurrencyConversionService;
import com.alvaro.mission.service.CurrencyConversionService.ConversionResult;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.annotation.JobWorker;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MissionCodeWorker {

    private static final Logger LOGGER = LoggerFactory.getLogger(MissionCodeWorker.class);
    private final CurrencyConversionService conversionService;

    public MissionCodeWorker(CurrencyConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @JobWorker(type = "converter-moeda")
    public Map<String, Object> converterMoeda(ActivatedJob job) {
        Map<String, Object> variaveis = job.getVariablesAsMap();
        ConversionResult resultado = conversionService.converter(
                variaveis.get("valor"),
                variaveis.get("moeda"));

        LOGGER.info(
                "Job {} concluído | moeda={} | valor={} | cotacao={} | valorBrl={} | recibo=\"{}\"",
                job.getKey(),
                resultado.moeda(),
                resultado.valor().toPlainString(),
                resultado.cotacao().toPlainString(),
                resultado.valorBrl().toPlainString(),
                resultado.recibo());

        return resultado.comoVariaveis();
    }
}
