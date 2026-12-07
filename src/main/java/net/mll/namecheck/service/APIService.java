package net.mll.namecheck.service;

// TODO: custom service
public enum APIService {
	AUTO(new Laby()), // TODO
	LABY(new Laby()),
	CRAFTY(new Crafty());
	// TODO: custom api
	// TODO: mojang api :sob:

	private final Service service;

	APIService(Service service) {
		this.service = service;
	}

	public Service getService() {
		return service;
	}
}
