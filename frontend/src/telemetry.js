import { registerInstrumentations } from '@opentelemetry/instrumentation';
import { Resource } from '@opentelemetry/resources';
import { SemanticResourceAttributes } from '@opentelemetry/semantic-conventions';
import { WebTracerProvider } from '@opentelemetry/sdk-trace-web';
import { DocumentLoadInstrumentation } from '@opentelemetry/instrumentation-document-load';
import { FetchInstrumentation } from '@opentelemetry/instrumentation-fetch';
import { XMLHttpRequestInstrumentation } from '@opentelemetry/instrumentation-xml-http-request';
import { UserInteractionInstrumentation } from '@opentelemetry/instrumentation-user-interaction';
import { ZipkinExporter } from '@opentelemetry/exporter-zipkin';
import { BatchSpanProcessor } from '@opentelemetry/sdk-trace-web';
import { ZoneContextManager } from '@opentelemetry/context-zone';

const USE_JAEGER = process.env.REACT_APP_USE_JAEGER === 'true';
const JAEGER_ENDPOINT = process.env.REACT_APP_JAEGER_ENDPOINT || 'http://localhost:14268/api/traces';
const ZIPKIN_ENDPOINT = process.env.REACT_APP_ZIPKIN_ENDPOINT || 'http://localhost:9411/api/v2/spans';

const exporter = USE_JAEGER
  ? new ZipkinExporter({
      url: 'http://localhost:9411/api/v2/spans',
    })
  : new ZipkinExporter({
      url: ZIPKIN_ENDPOINT,
    });

const resource = new Resource({
  [SemanticResourceAttributes.SERVICE_NAME]: 'user-profiling-frontend',
  [SemanticResourceAttributes.SERVICE_VERSION]: '1.0.0',
});

const provider = new WebTracerProvider({
  resource: resource,
});

provider.addSpanProcessor(new BatchSpanProcessor(exporter));

provider.register({
  contextManager: new ZoneContextManager(),
});

registerInstrumentations({
  instrumentations: [
    new DocumentLoadInstrumentation({
      enabled: true,
    }),
    new FetchInstrumentation({
      enabled: true,
      propagateTraceHeaderCorsUrls: [
        /http:\/\/localhost:8080\/api/,
        /http:\/\/localhost:3000\/api/,
      ],
      clearTimingResources: true,
    }),
    new XMLHttpRequestInstrumentation({
      enabled: true,
      propagateTraceHeaderCorsUrls: [
        /http:\/\/localhost:8080\/api/,
        /http:\/\/localhost:3000\/api/,
      ],
    }),
    new UserInteractionInstrumentation({
      enabled: true,
      eventNames: ['click', 'submit', 'keypress'],
    }),
  ],
});

export default provider;
