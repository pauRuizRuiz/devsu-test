package com.devsu.mscuentas.application.service.impl;

import com.devsu.mscuentas.application.dto.CuentaDto;
import com.devsu.mscuentas.application.mapper.CuentaMapper;
import com.devsu.mscuentas.application.service.CuentaService;
import com.devsu.mscuentas.domain.entity.Cuenta;
import com.devsu.mscuentas.domain.repository.CuentaRepository;
import com.devsu.mscuentas.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final CuentaMapper cuentaMapper;

    @Override
    @Transactional
    public CuentaDto.Response crear(CuentaDto.Request request) {
        if (cuentaRepository.existsByNumeroCuenta(request.getNumeroCuenta())) {
            throw new ResourceNotFoundException(
                    "Ya existe una cuenta con número: " + request.getNumeroCuenta());
        }
        Cuenta cuenta = cuentaMapper.toEntity(request);
        Cuenta saved = cuentaRepository.save(cuenta);
        log.info("Cuenta creada: numeroCuenta={}", saved.getNumeroCuenta());
        return cuentaMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaDto.Response> listarTodas() {
        return cuentaRepository.findAll().stream()
                .map(cuentaMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaDto.Response buscarPorNumeroCuenta(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .map(cuentaMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada: " + numeroCuenta));
    }

    @Override
    @Transactional
    public CuentaDto.Response actualizar(String numeroCuenta, CuentaDto.Request request) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada: " + numeroCuenta));
        cuentaMapper.updateEntity(cuenta, request);
        return cuentaMapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional
    public CuentaDto.Response actualizarParcial(String numeroCuenta, CuentaDto.Request request) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada: " + numeroCuenta));
        if (request.getTipoCuenta() != null) cuenta.setTipoCuenta(request.getTipoCuenta());
        if (request.getSaldoInicial() != null) cuenta.setSaldoInicial(request.getSaldoInicial());
        if (request.getEstado() != null) cuenta.setEstado(request.getEstado());
        return cuentaMapper.toResponse(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional
    public void eliminar(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada: " + numeroCuenta));
        cuentaRepository.delete(cuenta);
        log.info("Cuenta eliminada: numeroCuenta={}", numeroCuenta);
    }
}