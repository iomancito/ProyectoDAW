package com.web_service;

import java.beans.PropertyDescriptor;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;

public class Utils {

	/*
	 * Método para obtener errores de validación
	 */
	public static ResponseEntity<?> obtenerErrores(BindingResult br) {
		ResponseEntity<?> responseEntity = null;

		//logger.debug("El alumno trae fallos");
		List<ObjectError> listaErrores = br.getAllErrors();
		//listaErrores.forEach((ObjectError error) -> // esta función en realidad es accept
		//{
			//logger.error(error.toString());
		//});
		// Collections.sort(listaErrores, (o1, o2)->
		// o1.toString().compareTo(o2.toString()));
		responseEntity = ResponseEntity.status(HttpStatus.BAD_REQUEST).body(listaErrores);
		return responseEntity;
	}
	
    public static void copyNonNullProperties(Object src, Object target) {
        BeanWrapper srcWrap = new BeanWrapperImpl(src);

        String[] nullPropertyNames = Arrays.stream(srcWrap.getPropertyDescriptors())
                .map(PropertyDescriptor::getName)
                .filter(name -> srcWrap.getPropertyValue(name) == null)
                .toArray(String[]::new);

        BeanUtils.copyProperties(src, target, nullPropertyNames);
    }
}
