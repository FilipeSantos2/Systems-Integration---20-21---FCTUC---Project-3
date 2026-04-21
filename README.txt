Consideramos que esteja a utilizar o servidor Wildfly nos passos seguintes.
Todos os projetos de seguida mencionados foram feitos com a versão 1.8 do compilador java. Ao carregar os projetos, certifique-se que tem esta versão para evitar erros de compatibilidade.

Como correr o projeto:
	- No ficheiro standalone-full do wildfly, altere a base de dados que deve ser utilizada pela aplicação, para a que pretende utilizar.

	- Project3_EJB
		-Corra o projeto no Wildfly (Run on Server)

	- Project3_Admin
		-Corra a classe Admin.java como Java Application, para ter acesso a todas as funções do administrador.

	- Project3_Researchers
		-Corra a classe Researchers_App.java para ter acesso à aplicação dos clientes
		-Para ter vários clientes a correr basta correr esta classe várias vezes (aconselha-se o uso de várias janelas)	