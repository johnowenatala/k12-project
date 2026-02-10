<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8" />
<title>Respuesta a Comentario</title>
</head>

<body style="margin:0; padding:0;">

	<table width="100%" border="0" cellspacing="0" cellpadding="0" style="text-align:center;width:100%;height:100%;background-color:#eee;">
		<tr>
			<td>
			
				<div style="padding:10px;background-color:#eca44d;width:720px;margin:10px auto;">
					<table width="100%" border="0" cellspacing="0" cellpadding="0" style="text-align:left;background:#fff;table-layout:fixed">
						<tr>
							<td style="padding:20px;width:80%;">
								<h2 style=" margin-top:0;font:bold italic 19px/24px 'Trebuchet MS', Arial, Helvetica, sans-serif;color:#d48628;border-bottom:1px solid #eca44d;">Respuesta a su comentario</h2>
								<p style="font:13px/15px Tahoma, Geneva, sans-serif;color:#444;">Estimado(a) <strong>${fullName}</strong>,<br />
									<strong>${sourceName}</strong> ha respondido lo siguiente a su entrega en el <strong>buzón</strong> <a href="${url}" title="Link al buzón" style="color:#d48628;">${title!"sin titulo"}</a> efectuada el ${dateTime}:</p>
								<blockquote style="margin:0;padding:20px;background:#f4f4f4;font:bold italic 13px/15px 'Trebuchet MS', Arial, Helvetica, sans-serif;color:#666;font-style:normal;font-weight:normal">${content}</blockquote>
								<p style="font:13px/15px Tahoma, Geneva, sans-serif;color:#444;">Le saludan atentamente, &laquo;${siteName}&raquo; y Equipo k12.</p>
							</td>
							<td style="width:20%;vertical-align:top;"><img src="http://static.k12.cl/mailing/comment-notification.png" width="136" height="136" alt="k12" style="border:none;" /></td>
						</tr>
					</table>
				</div>
				<p style="font:10px/13px Tahoma, Geneva, sans-serif;color:#888;">Este correo ha sido enviado a <a href="mailto:${emailAddress}" style="color:#d48628;">${emailAddress}</a> como parte del servicio de notificación de la plataforma k12 utilizada en su institución.<br />
				Por favor no responda este mensaje, fue enviado desde una casilla no supervisada, por lo cual las respuestas a este correo no serán revisadas.</p>
			</td>
		</tr>
	</table>

</body>
</html>